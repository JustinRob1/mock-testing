# GHDOW: GitHub Data Overview & Weekday Analyzer

This project uses mock testing to analyze and summarize your GitHub repository data. It provides insights into your coding patterns and repository statistics.

## Overview

GHDOW connects to your GitHub account using an OAuth token and aggregates data across all your repositories. It helps you understand your coding habits and repository statistics, making it a useful addition to your developer portfolio.

## Features

- **Most Popular Commit Day**: Find out which day of the week you commit most frequently.
- **Most Popular Commit Month**: Discover the month with the highest commit activity.
- **Average Time Between Commits**: Calculate the average interval between your commits.
- **Average Number of Open Issues**: See how many issues are typically open across your repositories.
- **Average Pull Request Open Time**: Measure how long your pull requests stay open before being closed.
- **Average Number of Collaborators**: Get the average number of collaborators per repository.

## How to Run

1. **Clone the repository**  
   ```sh
   git clone https://github.com/yourusername/ghdow.git
   cd ghdow
   ```

2. **Set up your OAuth token**
Save your token in a file named githubOAuthToken.txt in your home directory.

3. **Build the project using Gradle**  
   ```sh
   ./gradlew build
   ```

4. **Run the application**  
   ```sh
   ./gradlew run
   ```
    Alternatively, you can run the main class directly:
    ```sh
    java -cp build/classes/java/main ca.ualberta.cs.cmput402.ghdow.Main
    ```

5. **Run tests**  
   To execute the unit tests, use:
   ```sh
   ./gradlew test
   ```
