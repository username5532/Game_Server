# Game_Server

Hello, thank you for your time to read the README.
Currently I am trying to write a Java server using NIO socket select to allow for networking handling multiple clients.
For persistent storage I am using gson, with hopes of in the future to begin incorporating SQL, along with applying security features such as hashing passwords and sanitizing data. 
Currently where I am at the time of writing this, a client connects to server, server prompts client with the option to "login" or "sign up", (which is still a work in progress) after logged in, the game is "playing".
I suppose the game I am trying to write is based off of purchasing seeds, planting them, and then selling the plants you have grown. 

As time progresses I intend to improve this README, along with progressing many other things in this repository. 

Currently the commands I use for running both the server and commands are as follows.
Inside the Main directory the command is. 
javac -cp "lib/*" -sourcepath . -d server-classes Main.java; java -cp "server-classes;lib/*" Main

Inside the JavaClient folder to run the client the command is.
javac -d client-classes Main.java; java -cp client-classes JavaClient.Main

Thank you for reading,
Nicholas. 
