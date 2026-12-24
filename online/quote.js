function quote(cap,months,plan=null,now=Date.now()){
 if(!Number.isInteger(cap)||cap<1||cap>99999||![1,3,6,12].includes(months))throw Error('invalid tier');
 const rate=n=>59000+Math.min(15,Math.max(0,n-5))*9000+Math.min(30,Math.max(0,n-20))*7000+Math.min(50,Math.max(0,n-50))*6000+Math.max(0,n-100)*5000;
 const active=plan&&plan.end>now,upgrade=!!active&&cap>plan.cap;
 if(active&&cap<plan.cap)throw Error('active capacity');
 if(upgrade)months=plan.months;
 const discount=({1:0,3:10,6:20,12:30})[months],monthly=rate(cap),base=monthly*months,full=base*(100-discount)/100;
 const start=upgrade?plan.start:active?plan.end:now,end=upgrade?plan.end:start+months*30*86400000;
 const amount=upgrade?Math.ceil((rate(cap)-rate(plan.cap))*months*(100-discount)/100*(end-now)/(end-start)):full;
 return {cap,months,start,end,monthly,discount,full,amount,upgrade};
}
