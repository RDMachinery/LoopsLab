# Loops Lab

**Little square creatures that copy themselves, evolve and shrink, until you find the genes that stop them.**

![Evoloops evolving in a dish, coloured by size](images/evoloops.gif)

This starts as a single loop of size 8, in violet. It copies itself, the copies collide, and some of the damaged ones still work. Smaller loops copy faster, so they take over. Nothing in the rules mentions evolution. It just happens.

## Running it

You need Java 17 or later. There is nothing to install or build.

```
java LoopsLab.java
```

## Langton's loop, 1984

![Langton's loop making a copy of itself](images/langton-copying.gif)

Chris Langton wanted the simplest thing that could copy itself. Each cell looks only at itself and its four neighbours, and follows a list of 219 rules. The genes run round the ring, and each time they pass the junction a copy goes down the arm, which grows and turns until it closes into a new loop. It takes 151 steps.

![A colony of Langton's loops, alive at the edges and dead in the middle](images/langton-colony.png)

A loop with no room left loses its genes and dies where it stands, so the colony grows like a coral reef.

## Sayama's Evoloop, 1999

![The main window](images/evoloop.png)

Hiroki Sayama let damaged loops dissolve, which makes room, and let collisions muddle their genes. That was enough for them to evolve.

- **Click** a loop to read its genes: green for grow, gold for turn, grey for do nothing.
- **Drag** across the dish to poison the loops there.
- **Type in a genome of your own.** A loop of size n needs n Gs, two Ts and n - 2 Cs. There can be no G between the two Ts, and there must be one straight after them. Size 4 is the smallest that works.

## Does evolution build anything up here?

![The experiment: sixteen dishes, with more genes locked in each](images/experiment.png)

Every row starts from a loop of size 8 with the same 16 genes. Only their order differs.

In 2004 Salzberg, Antony and Sayama found that one stretch of the genes is passed on unchanged: the turn, along with any do-nothing genes just before it or inside it. A loop of size n needs n - 2 do-nothing genes, so if k of them are locked, the loop shouldn't be able to shrink below size k + 2.

That is what happens here.

| Do-nothing genes locked | Expected limit | Smallest working loop seen, in each dish |
|---|---|---|
| 0 | 4 | 4, 4 |
| 1 | 4 | 4, 4 |
| 2 | 4 | 5, 6 |
| 3 | 5 | 5, 7 |
| 4 | 6 | 6 |
| 5 | 7 | 7 |
| 6 | 8 | 8 |
| 6, run five times longer | 8 | 8, 8, 8, 8, **7** |

With shrinking ruled out, some loops grew. In two of the five long runs, size 9 took over. In the other three, bigger loops came and went.

## How far to trust this

- **The lock is not perfect.** In one long run a working loop of size 7 got through, about 240,000 steps in. It was gone within about 1,000.
- **Five long runs is not many.** They show that loops can grow, not how often they do. Those five differ only in the size of the dish.
- **Nobody here knows why the lock works.** The 2004 paper said that it had yet to be explained.
- **The rules are the published ones,** as collected for the Golly program. The counting of loops and genes is this program's own, and it can miss a loop that is part-way through copying.
- **Nothing is random once a dish has started,** so the experiment gives the same result every time. It takes a few minutes.

To check the rules, the 151-step copy, the shrinking and the lock:

```
java LoopsLab.java --test
```

## Is it new?

No. The loops, the shrinking and the lock were all found by the people below, who also saw a drift towards larger loops in a bigger one that couldn't shrink. This program lets you see it for yourself.

- C. Langton, "Self-reproduction in cellular automata", *Physica D*, 1984.
- H. Sayama, "A new structurally dissolvable self-reproducing loop evolving in a simple cellular automata space", *Artificial Life*, 1999.
- C. Salzberg, A. Antony and H. Sayama, ["Complex Genetic Evolution of Self-Replicating Loops"](https://bingdev.binghamton.edu/sayama/papers/alife9-evoloop.pdf), *Artificial Life IX*, 2004.

By Mario Gianota, with Claude.
