1. What is composite key ?
    A composite key in a database is a primary key made up of two or more columns that together uniquely identify a row in a table.
        CREATE TABLE Course_Enrollment (
        student_id INT,
        course_id VARCHAR(10),
        enrollment_date DATE,
        PRIMARY KEY (student_id, course_id)
        );
2. Index - Primary and others.
    1. Clustered Index: Primary Index (Primary Key Index)
        Automatically created when you define a primary key while creating the table.
        Ensures uniqueness of the key column(s).
        Clustered index by default in many databases (like SQL Server), meaning the table data is physically stored in the order of the index.
    2. Non Clustered Index
        Separate structure from the actual table data.
        Contains pointers (row locators) to the actual data rows.
        You can create multiple non-clustered indexes on a single table.
        Ideal for columns frequently used in:
        WHERE clauses
        JOIN conditions
        ORDER BY or GROUP BY
        Ex: CREATE INDEX idx_department ON employees(department);
3. Inner join vs Outer Join

## 🔗 1. **INNER JOIN**

- Returns **only the matching rows** from both tables.
- If there's **no match**, the row is **excluded** from the result.

### ✅ Example:
```sql
SELECT *
FROM employees e
INNER JOIN departments d ON e.department_id = d.id;
```

This will return only employees who belong to a department.

## 🔗 2. **OUTER JOIN**

Returns **all rows** from one or both tables, even if there's **no match**. There are three types:

### 🔸 a. **LEFT OUTER JOIN (or LEFT JOIN)**
- Returns **all rows from the left table** and matched rows from the right.
- If no match, right-side columns will be `NULL`.

```sql
SELECT *
FROM employees e
LEFT JOIN departments d ON e.department_id = d.id;
```

Shows all employees, even those without a department.

---

### 🔸 b. **RIGHT OUTER JOIN (or RIGHT JOIN)**
- Returns **all rows from the right table** and matched rows from the left.
- If no match, left-side columns will be `NULL`.

```sql
SELECT *
FROM employees e
RIGHT JOIN departments d ON e.department_id = d.id;
```

Shows all departments, even those with no employees.

---

### 🔸 c. **FULL OUTER JOIN**
- Returns **all rows from both tables**.
- If there's no match on either side, the missing side will be `NULL`.

```sql
SELECT *
FROM employees e
FULL OUTER JOIN departments d ON e.department_id = d.id;

4. Window functions 
    Window functions perform calculations across a set of table rows that are related to the current row, without collapsing the result set like aggregate functions do.
    They are used with the OVER() clause to define a window (or partition) of rows.

5. Given employee and department tables
   Find the top 3 highest-paid employees in  each department.

      step 1: join the tables
      step 2: rank the employees within each department using Window function row_number()
      step 3: filter employees in each department to get top 3

        WITH RankedEmployee AS (
            SELECT 
                e.*, 
                ROW_NUMBER() OVER (PARTITION BY e.department_id ORDER BY e.salary DESC) AS rank
            FROM 
                employee e
            INNER JOIN 
                department d ON e.department_id = d.department_id
        )
        SELECT * 
        FROM RankedEmployee 
        WHERE rank <= 3;


2) Write an SQL Query to return employee Name and Department name where Employee Table have EMpID, Name , dept, salary and Department table have dept_id and dept_name

SELECT e.name AS employee ,d.dept_name AS department
FROM emploee e
JOIN department d
ON e.dept = d.dept_id;

3) Wrtire an SQL query to return Emp Name and Department name , Also return the Employees who are not assgined to any department yet

SELECT e.name AS employee,d.dept_name AS department
FROM employee e
LEFT JOIN department d
ON e.dept = d.dept_id;

5) Write a Query to return the department name  , max min and average salary of that department

SELECT
  d.dept_name,
  MAX(e.salary) AS max_salary,
  MIN(e.salary) AS min_salary,
  AVG(e.salary) AS avg_salary
FROM 
  employee e
JOIN 
  department d ON e.dept = d.dept_id
GROUP BY 
  d.dept_name;

10. Self Join

    A self join is a regular join where a table is joined with itself. It’s useful when you want to compare rows within the same table — for example, to find relationships between employees and their managers,

Question : Give first name, last name of employee and their manager whose country is India

SELECT
    e.first_name AS employee_first_name,
    e.last_name AS employee_last_name,
    m.first_name AS manager_first_name,
    m.last_name AS manager_last_name
FROM 
    employees e
INNER JOIN 
    employees m ON m.employee_id = e.manager_id
WHERE 
    e.country = 'India';


10. How can you calculate the average salary of employees grouped by their department while also filtering out departments with less than five employees?
SELECT department_id, AVG(salary) AS average_salary
FROM Employees
GROUP BY department_id
HAVING COUNT(employee_id) >= 5;


4. Relationship of jpa vs hibernate
5. JPA - Explain how to implement @ManyToMany, @ManyToOne and @OneToOne annotations.
6. How to use composite key in JPA ?

7. Which object is locked in Synchronized Map ?
8. 
