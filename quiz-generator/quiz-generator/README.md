\# AI Quiz Generator



A Java console application that converts study notes into structured quiz questions using Google's Gemini API.



\## Tech Stack

\- Java (HttpClient, org.json)

\- Google Gemini API (gemini-flash-latest)



\## How it works

1\. Takes study notes as input text

2\. Sends a prompt to the Gemini API requesting quiz questions in JSON format

3\. Parses the JSON response and prints a clean, readable quiz (question, 4 options, correct answer)



\## How to run

1\. Get a free Gemini API key from \[aistudio.google.com](https://aistudio.google.com)

2\. Set it as an environment variable: `$env:GEMINI\_API\_KEY = "your-key"`

3\. Compile: `javac -cp json.jar QuizGenerator.java`

4\. Run: `java -cp ".;json.jar" QuizGenerator`



\## Sample Output

!\[Quiz output screenshot](output.png)

