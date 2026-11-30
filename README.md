# Spending Tracker

A Java command-line tool that tracks my purchases by category so I can see where my money goes each month.

## The Problem

As a college student, I need to keep a budget, but it's hard to tell where my money goes. I want to see clearly where my money is going, whether it goes to food, gas, or shopping, so I can see where I'm overspending. This Java command-line tool lets me enter purchases and see how much I spend in each category.

## How It Works

When I start the program, it loads my saved purchases from purchases.csv. Then it shows a menu with 5 options and keeps going until I quit:

1. Add a purchase: I type the amount, category, and date (MM-DD-YYYY). If the category is new, it gets made automatically. If I type something wrong, it tells me instead of crashing.
2. Add a category: I can make a category before I spend anything in it.
3. View totals: shows how much I spent in each category this month, and last month next to it.
4. View top category: shows which category I spent the most on this month.
5. Quit: saves all my purchases to purchases.csv so they're there next time.

![System diagram](docs/system-diagram.png)

Option 1 in detail:

![Add a purchase in detail](docs/system-diagram-purchase.png)

## Tech Stack

- Language: Java 25 or newer
- Libraries: Built-in Java only
- Storage: CSV file (purchases.csv)
- Tools: Git, GitHub, IntelliJ, terminal

## Setup

1. Install JDK 25 or newer, then check it in a terminal:

```
java -version
```

2. Clone the repo and go into the src folder:

```
git clone https://github.com/hslakhan0/spending-tracker.git
cd spending-tracker/src
```

3. Compile and run:

```
javac Main.java
java Main
```

## Example Run

```
No saved purchases yet.
Welcome to HL's Spending Tracker!

1. Add a purchase
2. Add a category
3. View totals
4. View top category
5. Quit
Choose an option: 1
Amount: 12.50
Category: Food
Date (MM-DD-YYYY): 11-29-2026
Purchase added! Total purchases: 1

Choose an option: 1
Amount: 30
Category: Gas
Date (MM-DD-YYYY): 11-20-2026
Purchase added! Total purchases: 2

Choose an option: 1
Amount: abc
That amount is not a number, so the purchase was not added.

Choose an option: 3
Spending this month:
Food: $12.50 (last month: $0.00)
Gas: $30.00 (last month: $0.00)

Choose an option: 4
Top category: Gas ($30.00)

Choose an option: 5
Saved 2 purchases.
Goodbye!
```

## Roadmap

- [x] Step 1: Welcome message
- [x] Step 2: Purchase class to hold each purchase
- [x] Step 3: Menu that runs until I quit
- [x] Step 4: Add a purchase (amount, category, date)
- [x] Step 5: Create new categories
- [x] Step 6: See the total for every category this month
- [x] Step 7: Show which category has the most spending
- [x] Step 8: Save purchases to a file and load them on startup
- [x] Step 9: Handle bad input
- [x] Compare this month to last month
- [ ] Budget limits per category with warnings
- [ ] Edit or delete a purchase
- [ ] Track subscriptions

## Demo

[Watch the demo video](https://youtu.be/kIBsqD4UWV0)