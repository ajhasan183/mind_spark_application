🧠 MindSpark
MindSpark is an exciting Android app that challenges your brain daily with creative video riddles and puzzles! Sharpen your mind, unlock achievements, and customize your profile — all while having fun with engaging video-based brain games.

✨ Features
🔐 User Authentication
Easy sign-up, login, and password reset with Firebase Authentication.

🎥 Daily Video Riddles
Watch and solve a curated feed of challenging video riddles fetched live from Firestore.

✅❌ Instant Answer Feedback
Celebrate correct answers with success sounds, or get detailed explanations on wrong attempts.

🏅 Badge Collection System
Unlock badges for your achievements and track your progress in a sleek badge gallery.

👤 Profile Customization
Edit your display name, upload your own avatar or choose from predefined avatars.

🔔 Push Notifications
Stay updated with Firebase Cloud Messaging alerts about new riddles and app news.

📱 Modern & Responsive UI
Edge-to-edge design, bottom navigation, and smooth fragment transitions for seamless user experience.

🛠 Tech Stack
Android Studio (Java)

Firebase Authentication, Firestore, Storage, Cloud Messaging

Glide for image loading

RecyclerView, BottomNavigationView, AlertDialogs

MediaPlayer for audio feedback

🚀 Installation & Setup
Clone the repo:

bash
Copy
Edit
git clone https://github.com/yourusername/mindspark.git
cd mindspark
Open in Android Studio:
Load the project folder.

Configure Firebase:

Create a Firebase project in the Firebase Console.

Add an Android app and download google-services.json.

Place it inside the app/ directory.

Enable Email/Password Authentication.

Set up Firestore collections: videos, Badges, and Users.

Configure Firebase Storage for avatars and video hosting.

Enable Firebase Cloud Messaging for push notifications.

Run the app:
Connect a device or emulator and hit Run!

🗂 Project Structure
Activities:
SplashScreen, LoginActivity, SignUpActivity, MainActivity, CorrectAnswerActivity, WrongAnswerActivity

Fragments:
HomeFragment (video riddles), SearchFragment, BadgesFragment, ProfileFragment

Adapters:
For riddles, badges, avatars RecyclerViews.

Classes:
Helper and manager classes: AuthManager, BadgeManager, UserManager, plus data models like Riddle and Badge.

🎯 How to Use
Create an account or log in.

Browse and solve video riddles on the home screen.

Search riddles by title with the search tab.

View and collect badges to track your achievements.

Customize your profile — change your name and avatar.

Receive push notifications for updates and new challenges.

🤝 Contribution
Contributions and feedback are warmly welcomed! Please open issues or submit pull requests.

📄 License
This project is licensed under the MIT License. See the LICENSE file for details.

📬 Contact
Developed by Asma Hasan
✉️ ajhasan4321@gmail.com
🌐 https://github.com/ajhasan183
