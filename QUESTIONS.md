# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
I wouldn't refactor Store/Product to work like Warehouse does - with its own domain model, ports,
and use-cases separate from the database code - because Store/Product have no real business
rules beyond basic validation. Adding that extra structure there would just be ceremony with no
payoff. I'd reserve it for entities like Warehouse that actually have multiple validation rules
and a multi-step lifecycle (create/replace/archive) to manage. The right pattern depends on how
much complexity the entity actually has, not on keeping every entity consistent with every other
one.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
For this kind of service, I would pick handwritten endpoints over generated ones. We ran into a
real problem with the generated Warehouse code: we could not even make it return a 201 status
code properly, because the framework reads some settings from the generated interface, not from
our own code. That kind of friction is not worth it when there are not many outside teams
depending on a fixed API contract.

If other teams or outside partners needed to agree on the API shape before any code was written,
I would choose the generated approach instead. In that case, having one clear, machine-readable
contract (the yaml file) is more important than how easy the code is to write. But for a small
service like this one, I would rather write the endpoints by hand and add a tool that automatically
builds API documentation from the code afterwards (like Swagger).
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
With limited time, I would test the risky parts first - the code with real business rules, like
Warehouse's validation and its create/replace/archive flow. I would use fast unit tests that
don't need a database, because they give the most value for the least time. For each feature, I
would also add one simple end-to-end test, just to check that everything is connected correctly.
I wouldn't add many more than that, because the unit tests below already check the details.

I would also add an automatic coverage check in CI, so test quality doesn't drop over time
without anyone noticing. Last, I would rather write a test that checks the real result (for
example, that the data is actually saved) than a test that only checks that a function was
called - the second kind can still pass even if something is broken.
```