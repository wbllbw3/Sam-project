# Class 09 — Homework: data format for my app

The class questions:

> **2) What choices do you have for your app Data Format?**
> **3) Explain why you would choose one over the other?**
> **4) Do you have question?**

## 2. What choices do I have for my app data format?

My Gacha Simulator is a single HTML file. Its save data — pulls left, pity counter,
owned cards and counts, the last 200 pulls, dust, stats and settings — could be stored as:

- **JSON** — nested objects and arrays, e.g. `{"owned": {...}, "history": [...]}`.
  This is the format I use now: the save is a JSON string inside `localStorage`, and
  Export/Import save is a `.json` file.
- **CSV** — one table, e.g. `card, rarity, count`.
- **XML** — structured text written with tags.
- **Plain text** — one line per pull, e.g. `SSR, Cube, 60`.
- **LocalStorage string** — the browser's key/value store holds strings; mine happens
  to hold a JSON string. It is a storage location, not a data format.
- **SQLite / IndexedDB** — a database, storing rows/objects instead of one string.
- **Binary** — a custom compact byte format.

## 3. Why do I choose one over the other?

I choose **JSON** over the other formats:

- My save holds **nested data** (cards → counts → history → stats). JSON supports
  objects and arrays naturally; CSV is flat, and XML is more verbose.
- JavaScript has **built-in support**: `JSON.stringify()` and `JSON.parse()` need no
  extra library, which keeps the game a single file.
- It is **readable and easy to debug** — I can open an exported save and check it.
- It works with **`localStorage`** and my **Export/Import** feature directly.
- A database such as **SQLite/IndexedDB** is heavier than needed for 1,000 pulls and
  a 200-row history in a small offline game.

## 4. My question (homework question)

> **For my Gacha Simulator, I save the game as JSON in `localStorage`. Is that still a
> good choice if the history grows, or should I use IndexedDB instead?**

Context: the save is one JSON string in `localStorage`; the history is capped at the
last 200 pulls. `localStorage` gives about 5 MB per site, while IndexedDB can store
much more and supports structured queries — but it is asynchronous and more complex.
I would like to ask whether switching is worth it once history grows.
