# FCI Seminar Management System - User Manual

A Java Swing application for managing Postgraduate Academic Research Seminars with three user roles.

---

## Getting Started

### Running the Application
1. Ensure you are in the root directory
1. Compile: `javac Main.java`
2. Run: `java Main`

### Login
Enter your name, email, and select your role (Student/Evaluator/Coordinator) to access the system.

---

## Student Guide

### Register for Seminar
1. Go to **Register** tab
2. Fill in research title, abstract, and supervisor name
3. Select presentation type (Oral or Poster)
4. Click **Submit Registration**

### Upload Presentation
1. Go to **Upload** tab
2. Click **Choose File** to select your presentation file
3. Click **Upload** to save

### View Status
- **My Submissions** tab shows your registration details and assigned session
- **Evaluations** tab displays scores and feedback after evaluation

---

## Evaluator Guide

### View Assignments
1. **Assigned Sessions** tab lists sessions you're assigned to evaluate
2. Select a session to see its presentations

### Evaluate Presentations
1. Select a presentation from the list
2. Click **Evaluate Selected**
3. Score each criterion (1-10):
   - Problem Clarity
   - Methodology
   - Results
   - Presentation Quality
4. Add comments and click **Submit Evaluation**

---

## Coordinator Guide

### Manage Sessions
1. Go to **Sessions** tab
2. Fill in session name, date, time, venue, and type
3. Click **Create Session**
4. Use **Edit** or **Delete** buttons to modify sessions

### Assign Presentations to Sessions
1. Go to **Assignments** tab
2. Select a session and an unassigned submission
3. Click **Assign to Session**

### Assign Evaluators
1. In **Assignments** tab, select a session and evaluator
2. Click **Assign Evaluator**

### Manage Awards
1. Go to **Awards** tab
2. Click **Compute Winners** to calculate Best Oral and Best Poster based on evaluation scores
3. Use People's Choice voting buttons to record audience votes
4. Click **Generate Ceremony Agenda** for the awards ceremony document

### Generate Reports
1. Go to **Reports** tab
2. Click **Generate Schedule Report** for session schedules
3. Click **Generate Evaluation Report** for scoring summaries
4. Reports are saved as .txt files in the application directory

---

## Predefined Accounts

| Role | Name | Email |
|------|------|-------|
| Coordinator | Dr. Sarah Johnson | sarah.johnson@fci.edu |
| Evaluator | Dr. Michael Chen | michael.chen@fci.edu |
| Evaluator | Dr. Lisa Wang | lisa.wang@fci.edu |
| Evaluator | Dr. James Brown | james.brown@fci.edu |
| Student | Ahmad Rahman | ahmad.rahman@student.fci.edu |
| Student | Mei Ling Tan | meiling.tan@student.fci.edu |
| Student | John Smith | john.smith@student.fci.edu |

---

## Evaluation Scoring

| Criterion | Scale |
|-----------|-------|
| Problem Clarity | 1-10 |
| Methodology | 1-10 |
| Results | 1-10 |
| Presentation | 1-10 |

**Total Score** = Average of all criteria scores

---

## Awards

- **Best Oral Presentation**: Highest average score among oral presentations
- **Best Poster Presentation**: Highest average score among poster presentations
- **People's Choice**: Most votes from audience (manually tracked by Coordinator)
