import { summarize } from "./eventRules.mjs";
export { standing } from "./eventRules.mjs";
import { actions, catalog, record } from "./bookingFlow.js";

export async function loadStats() {
  const data = await catalog();
  const groups = await Promise.all(data.teams.flatMap(team =>
    Object.keys(actions).map(async kind =>
      (await actions[kind].list(team.teamId)).map(row => record(kind, row, data))
    )
  ));
  const history = groups.flat();
  return { ...data, history, ...summarize(data.events, history) };
}

