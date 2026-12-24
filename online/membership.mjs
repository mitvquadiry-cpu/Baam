// Separate integration module for a configured @supabase/supabase-js v2 client. Never ship a service key.
export function membership(client){
 const normalize=s=>{const n=s.trim().replace(/[۰-۹٠-٩]/g,c=>c.charCodeAt(0)%16);if(!/^09\d{9}$/.test(n))throw Error('موبایل نامعتبر');return '98'+n.slice(1)};
 async function check(query){const {data,error}=await query;if(error)throw error;return data}
 const refresh=()=>check(client.rpc('baam_my_units'));
 return {refresh,requestCode:number=>check(client.auth.signInWithOtp({phone:'+'+normalize(number)})),
 async verify(number,code){await check(client.auth.verifyOtp({phone:'+'+normalize(number),token:code.trim(),type:'sms'}));const units=await refresh();return {units,selected:units.length===1?units[0]:null}},
 save:(building,num,count,numbers,swap=false)=>check(client.rpc('baam_set_flat',{building_id:building,unit_no:num,people:count,mobiles:numbers.map(normalize),replace_household:swap}))};
}
