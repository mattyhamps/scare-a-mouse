# Game Center achievements

What goes into App Store Connect for each achievement, made by `tools/app/achievements.js` with the badges in this
folder. The "Game Center achievements" workflow puts them in (`tools/app/game-center.js` reads this table), or by hand:
the app → Game Center → Achievements. The **Achievement ID** must be exactly as below: the game
sends it (ACHIEVEMENTS in `js/game.js`), and it can never change once saved. Reference name: the same as the title.
Hidden: No. Achievable more than once: No. Points: 460 of Apple's 1000 in all.

| Achievement ID | Title | Before it's earned | Once earned | Points | Image |
| --- | --- | --- | --- | --- | --- |
| `pipsqueak.floor.outside` | Through the Gate | Clear the Outside and reach the castle gate. | You cleared the Outside and reached the castle gate. | 5 | `pipsqueak.floor.outside.png` |
| `pipsqueak.floor.cellars` | Cellars Cleared | Clear every level in the cellars. | You cleared the cellars. | 10 | `pipsqueak.floor.cellars.png` |
| `pipsqueak.floor.first_floor` | First Floor Cleared | Clear every level on the first floor. | You cleared the first floor. | 15 | `pipsqueak.floor.first_floor.png` |
| `pipsqueak.floor.second_floor` | Second Floor Cleared | Clear every level on the second floor. | You cleared the second floor. | 20 | `pipsqueak.floor.second_floor.png` |
| `pipsqueak.floor.third_floor` | Third Floor Cleared | Clear every level on the third floor. | You cleared the third floor. | 25 | `pipsqueak.floor.third_floor.png` |
| `pipsqueak.floor.fourth_floor` | Fourth Floor Cleared | Clear every level on the fourth floor. | You cleared the fourth floor. | 30 | `pipsqueak.floor.fourth_floor.png` |
| `pipsqueak.floor.royal_floor` | Royal Floor Cleared | Clear every level on the royal floor. | You cleared the royal floor. | 35 | `pipsqueak.floor.royal_floor.png` |
| `pipsqueak.floor.towers` | On the Roof | Clear the towers and the roof. | You cleared the towers and the roof. | 40 | `pipsqueak.floor.towers.png` |
| `pipsqueak.floor.top` | Top of the Castle | Help Pip reach the very top of the castle. | Pip made it to the top of the castle! | 50 | `pipsqueak.floor.top.png` |
| `pipsqueak.boss.first` | Boss Beaten | Beat your first boss level. | You beat your first boss level. | 5 | `pipsqueak.boss.first.png` |
| `pipsqueak.boss.all` | Every Boss | Beat all nine boss levels. | You beat all nine boss levels. | 50 | `pipsqueak.boss.all.png` |
| `pipsqueak.boss.clean` | No Help Needed | Beat a boss level without using a hint. | You beat a boss level without a single hint. | 15 | `pipsqueak.boss.clean.png` |
| `pipsqueak.flame.first` | Extra Hard | Solve your first extra-hard level. | You solved your first extra-hard level. | 10 | `pipsqueak.flame.first.png` |
| `pipsqueak.flame.ten` | Ten Flames | Solve ten extra-hard levels. | You solved ten extra-hard levels. | 20 | `pipsqueak.flame.ten.png` |
| `pipsqueak.daily.first` | Daily Puzzler | Solve a daily puzzle. | You solved your first daily puzzle. | 5 | `pipsqueak.daily.first.png` |
| `pipsqueak.streak.7` | One Week | Solve the daily puzzle 7 days in a row. | You solved the daily puzzle 7 days in a row. | 10 | `pipsqueak.streak.7.png` |
| `pipsqueak.streak.30` | One Month | Solve the daily puzzle 30 days in a row. | You solved the daily puzzle 30 days in a row. | 25 | `pipsqueak.streak.30.png` |
| `pipsqueak.streak.100` | Hundred Days | Solve the daily puzzle 100 days in a row. | You solved the daily puzzle 100 days in a row. | 40 | `pipsqueak.streak.100.png` |
| `pipsqueak.streak.365` | A Whole Year | Solve the daily puzzle 365 days in a row. | You solved the daily puzzle every day for a year. | 50 | `pipsqueak.streak.365.png` |
