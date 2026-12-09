# Chapter 8: library design (Questions 1 and 2)

Diagram: [library-uml-starter.puml](../../plantuml/exercises/library-uml-starter.puml)

## Question 1: noun-verb analysis

### Nouns

| Noun | Decision | Reason |
|---|---|---|
| library | class `Library` | owns the catalogue, members, loans and holds |
| member | class `Member` | has state and takes actions |
| item | abstract class `Item` | shared title and catalogue number |
| book, DVD | classes `Book`, `DVD` | kinds of item with their own loan period |
| reference-only item | class `ReferenceItem` | an item that cannot be borrowed |
| librarian | class `Librarian` | takes actions members cannot |
| hold | class `Hold` | must be remembered: who is waiting for what |
| loan ("on loan") | class `Loan` | records who has an item and when it is due |
| title, catalogue number | rejected | attributes of `Item` |
| member number | rejected | attribute of `Member` |
| late fee | rejected | attribute of `Member` (only an amount to waive) |
| three weeks, one week | rejected | values of the loan period |
| catalogue | rejected | the collection of items held by `Library` |

### Verbs and responsibilities

| Responsibility | Class |
|---|---|
| borrow an item | `Library.borrow` (creates a `Loan`) |
| know the loan period | `Borrowable.getLoanPeriodWeeks` |
| log in with a member number | `Library.logIn` |
| place a hold | `Library.placeHold` (creates a `Hold`) |
| add an item to the catalogue | `Librarian.addItem`, which asks `Library.addItem` |
| waive a late fee | `Librarian.waiveLateFee`, which asks `Member.waiveLateFee` |

### Inheritance and interfaces

- **`Item` is a superclass.** Every item has a title and a catalogue number.
- **`Borrowable` is an interface** realized by `Book` and `DVD` only. Because
  `borrow` accepts a `Borrowable`, a reference-only item cannot be passed to it.
- **`Book` and `DVD` are subclasses**, although they differ only in loan period.
  A `loanPeriodWeeks` field would also work and would allow new periods without
  new classes. Subclasses keep each period fixed by the type of item.
- **Trade-off:** a reference-only book is a `ReferenceItem`, not a `Book`. If the
  library needed to treat it as a book, a "borrowable" setting on each item
  would be better, at the cost of checking it at run time.
- **No common supertype for `Member` and `Librarian`.** Both are people, but the
  specification gives them no shared state or behaviour: only members have a
  member number and late fees. If librarians also had to log in, a `User`
  superclass would be worth adding.

## Question 2: a member places a hold on an item that is on loan

### Finding the gaps

Starting from only the classes named in the specification:

1. **Gap:** nothing records whether an item is on loan. Added `Loan`, kept by
   `Library`, and `Library.isOnLoan`. Restarted.
2. **Gap:** nothing remembers the hold. Added `Hold`, kept by `Library`.
   Restarted.
3. **Gap:** the member has only a catalogue number, and nothing looks up the
   item. Added `Library.findItem`. Restarted.

### Final walk-through (no further changes)

| Step | Responsible | Collaborates with |
|---|---|---|
| 1. The member logs in with their member number | `Library.logIn` | `Member` |
| 2. The member asks for a hold using a catalogue number | `Library.placeHold` | `Member` |
| 3. The item is looked up | `Library.findItem` | `Item` |
| 4. Check that it is on loan (a reference-only item never is, so the hold is refused) | `Library.isOnLoan` | `Loan`, `Borrowable` |
| 5. Record the hold and report success | `Library.placeHold` | `Hold` |

### Which class should know whether an item is on loan?

- **`Library`, by looking through its `Loan` objects (chosen).** There is one
  source of truth, and the loan also holds the borrower and due date. The cost
  is that `Library` takes on more work, and every check is a search.
- **The item itself, with a field referring to its current `Loan`.** Checking is
  immediate, but the field has to be kept in step with the library's records,
  and reference-only items must not have it.

The specification does not say what happens when several members hold the same
item. This design allows several holds and leaves their order to `Library`.
