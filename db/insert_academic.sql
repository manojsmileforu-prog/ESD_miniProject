USE academic_erp;
INSERT INTO Domains(program,batch,capacity,qualification) VALUES ('M.Tech CSE',2025,100,'B.Tech'),('iMTech CSE',2026,80,'12th');
INSERT INTO Specialisation(code,name,description,year,credits_required) VALUES ('AIML','Artificial Intelligence & ML','AI track',2025,12),('SE','Software Engineering','SE track',2025,12);
INSERT INTO Courses(course_code,name,credits) VALUES ('CS501','Algorithms',4),('CS502','Machine Learning',4),('CS513','Enterprise Software Development',3);
INSERT INTO Grades(letter_grade,grade_points,comment) VALUES ('A',10,'Excellent'),('B',8,'Good'),('C',6,'Average');
-- REPLACE these emails with your two test Google accounts: student1 = Normal User; admin email goes in ADMIN_EMAILS env var
INSERT INTO Students(roll_number,first_name,last_name,email,graduation_year,domain_id,specialisation_id) VALUES
 ('MT2025001','Satish','Rao','satishaglawesatanshu@gmail.com',2027,1,1),('MT2025002','Ravi','Kumar','student2@gmail.com',2027,1,2);
INSERT INTO Student_Courses(student_id,course_id,grade_id) VALUES (1,1,1),(1,2,2),(1,3,1),(2,1,3),(2,2,3),(2,3,2);
INSERT INTO Organisations(name,address) VALUES ('Acme Tech','Bengaluru'),('DataWorks','Hyderabad');
INSERT INTO Placement(organisation_id,profile,description,intake,minimum_grade) VALUES (1,'ML Engineer','Build ML pipelines',5,8.5),(2,'Backend Developer','Java services',10,6.0);
INSERT INTO Placement_Filter(placement_id,specialisation_id,domain_id) VALUES (1,1,1),(2,NULL,1);
