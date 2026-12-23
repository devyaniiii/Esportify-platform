const assert = require("node:assert/strict");
(async()=>{
const {eventInfo,summarize,standing,closedReason} = await import("../../client/src/services/eventRules.mjs");
const when=Date.parse("2026-12-23T19:00:00+05:30");
const s=eventInfo({id:41,date:"2026-12-29",time:"18:00",slots:25,filled:0,fee:0},"scrim");
const t=eventInfo({id:41,startDate:"2027-01-01",time:"18:00",availableSlots:25,status:"Upcoming"},"tournament");
assert.notEqual(s.key,t.key);
assert.equal(s.left,25);
assert.equal(t.left,25);
const history=[{event:s,status:"CANCELLED"},{event:t,status:"CANCELLED"}];
assert.deepEqual(summarize([s,t,{...t,status:"LIVE"},{...s,left:0}],history,when),
  {total:2,cancelled:2,upcoming:0,scrims:[s],tournaments:[t]});
assert.equal(summarize([], [{event:{...s,left:0},status:"CONFIRMED"},{event:t,status:"REGISTERED"}],when).upcoming,2);
assert.equal(closedReason({...s,date:"2099-01-01",left:0}),"Full");
assert.equal(closedReason({...s,date:"2001-01-01"}),"Started");
assert.equal(closedReason({...t,status:"LIVE"}),"Registration closed");
assert.equal(standing({totalPoints:0}).points,0);
assert.equal(standing({totalPoints:22}).points,22);
console.log("Event IDs, booking counts, eligibility and score checks passed.");
})().catch(e=>{console.error(e);process.exitCode=1;});
