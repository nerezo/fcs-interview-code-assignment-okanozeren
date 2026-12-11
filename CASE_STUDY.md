# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**
```txt
Costs don't map 1:1 to a Warehouse or Store anymore. A Product can now be fulfilled by up to 2
different Warehouses for one Store, so a shared cost like transportation has to be split, not
charged to one place. Overhead needs an allocation rule everyone agrees on first - otherwise every
team computes "the cost" differently. The real question is who owns that formula, Finance or
Engineering? I've seen cost allocation turn into a political argument between business units once
a tool like this goes live, simply because nobody settled the method upfront.
```

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
```txt
A few concrete levers: consolidate Warehouses sitting far below their capacity, cut redundant
overlap where two Warehouses rarely both get used for the same Product and Store, and negotiate
transport rates once real volume data exists. I'd prioritize with a Pareto lens - find the small
set of Warehouse-Store pairs driving most of the cost, fix those first. But redundancy isn't free
to cut: fewer backup Warehouses per Store means more risk if one fails. Pilot on one Location
before rolling out everywhere.
```

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
```txt
If the Cost Control Tool's numbers don't match Finance's system, both lose credibility and people
fall back to spreadsheets. A nightly batch won't satisfy "real-time" - I'd emit events on
cost-relevant changes instead, like a Warehouse replacement or a new allocation. Events need to be
idempotent so a retry can't double-count. I'd still reconcile daily totals between the two
systems, because drift creeps in even with events, and it's cheaper to catch early than at audit
time.
```

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
```txt
Without forecasting, decisions like opening a new Warehouse happen too late, after capacity is
already a problem. This system already enforces a max capacity and a max Warehouse count per
Location, so forecasting demand against those limits is exactly how you'd decide ahead of time. It
needs historical cost and volume data - which depends on Scenario 1's tracking already existing -
and has to account for seasonality. Archiving a Warehouse must never delete its history, either;
you need it to judge whether past decisions worked.
```

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
```txt
The Business Unit Code ties a Warehouse's identity across a replacement - same operation, new
infrastructure. Lose the cost history and there's no way to tell if the replacement actually
worked, since replacements are usually done to cut cost or add capacity in the first place. The
system already checks that the new Warehouse's capacity and stock are compatible with the old one
before switching. Cost control should mirror that: compare the new Warehouse's early costs
against the old one's trailing baseline, instead of finding out at budget close that it cost more
than it saved.
```

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
