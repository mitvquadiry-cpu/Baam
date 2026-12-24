-- Run once in a fresh Supabase project. Enable verified phone OTP; disable anonymous sign-ins.
create schema baam_private;
revoke all on schema baam_private from public, anon, authenticated;
create table baam_private.building(id uuid primary key default gen_random_uuid(), manager uuid not null references auth.users, title text not null, trial_until timestamptz not null default now()+interval '72 hours', paid_until timestamptz, capacity int not null default 5 check(capacity between 1 and 99999));
create table baam_private.flat(b uuid references baam_private.building, num int check(num between 1 and 99999), occupants int not null check(occupants between 1 and 100), generation uuid not null default gen_random_uuid(), primary key(b,num));
create table baam_private.member(b uuid, num int, phone text check(phone ~ '^989[0-9]{9}$'), primary key(b,phone), foreign key(b,num) references baam_private.flat);
create function public.baam_set_flat(building_id uuid, unit_no int, people int, mobiles text[], replace_household boolean default false) returns void language plpgsql security definer set search_path='' as $$
declare h baam_private.building; total int;
begin
 select * into strict h from baam_private.building where id=building_id and manager=auth.uid() for update;
 if mobiles is null or cardinality(mobiles)>people then raise exception 'invalid count'; end if;
 if not exists(select from baam_private.flat where b=h.id and num=unit_no) then
 select count(*) into total from baam_private.flat where b=h.id;
 if total >= (case when h.paid_until>now() then h.capacity when h.paid_until is null and h.trial_until>now() then 5 else 0 end) then raise exception 'subscription required'; end if;
 end if;
 insert into baam_private.flat as f(b,num,occupants) values(h.id,unit_no,people) on conflict(b,num) do update set occupants=people,generation=case when replace_household then gen_random_uuid() else f.generation end;
 delete from baam_private.member where b=h.id and num=unit_no;
 insert into baam_private.member select h.id,unit_no,unnest(mobiles);
end $$;
create function public.baam_my_units() returns table(building_id uuid,title text,unit_no int,people int,household uuid) language sql stable security definer set search_path='' as $$
 select h.id,h.title,f.num,f.occupants,f.generation from auth.users a join baam_private.member m on m.phone=ltrim(a.phone,'+') join baam_private.flat f using(b,num) join baam_private.building h on h.id=m.b where a.id=auth.uid() and a.phone_confirmed_at is not null;
$$;
revoke all on function public.baam_my_units(),public.baam_set_flat(uuid,int,int,text[],boolean) from public,anon;
grant execute on function public.baam_my_units(),public.baam_set_flat(uuid,int,int,text[],boolean) to authenticated;
