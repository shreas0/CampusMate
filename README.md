# campusmate

hey, this is campusmate. made this app because juggling college timetables, assignments, random notes, and tracking attendance across different apps was super annoying.

it's a simple, clean, and completely offline student companion android app to keep track of daily college stuff in one spot.

download
you can download the ready-to-install apk directly from the repo:
[download campusmate.apk](apk/campusmate.apk)

what it has
- dashboard: shows today's date, quick schedule of your classes today, pending work count, and a warning if your attendance in any subject is dipping below 75%.
- timetable: add your classes for each day of the week, with room number, teacher, and timing. filter easily by day.
- assignments: list of homework and projects. has separate tabs for pending and completed with deadlines, plus a quick checkbox to mark things done.
- quick notes: simple digital notebook to write lecture notes or reminders with instant search.
- attendance tracker: logs total classes and attended classes with "+ present" and "+ absent" buttons. calculates your percentage and tells you how many classes in a row you need to attend to reach 75%, or how many you can safely bunk if you are above 75%.

tech stack
- kotlin
- jetpack compose (material 3)
- room database (for local offline storage)
- coroutines and stateflow

everything is stored locally on your device in room db. no accounts, no login, no internet needed, and no ads or tracking.

how to run it
1. clone this repo:
   git clone https://github.com/shreas0/CampusMate.git
2. open the folder in android studio
3. let gradle sync finish
4. connect your phone or start an emulator and hit run

or build the apk from terminal:
./gradlew assembleDebug
the apk will be in app/build/outputs/apk/debug/app-debug.apk.
