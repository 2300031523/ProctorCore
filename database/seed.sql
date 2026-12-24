
USE online_examination_system;

-- Insert one sample exam if it does not already exist.
INSERT INTO exams (
    exam_name,
    description,
    total_questions,
    total_marks,
    duration_minutes,
    created_by,
    is_active
)
SELECT
    'Java Fundamentals',
    'A sample exam covering Java basics.',
    5,
    10.00,
    30,
    user_id,
    TRUE
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1
    FROM exams
    WHERE exam_name = 'Java Fundamentals'
);

-- Insert five sample Java questions.
INSERT INTO questions (
    question_text, option_a, option_b,
    option_c, option_d, correct_option, created_by
)
SELECT
    'Which keyword is used to inherit a class in Java?',
    'implements', 'extends', 'inherits', 'super',
    'B', user_id
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM questions
    WHERE question_text = 'Which keyword is used to inherit a class in Java?'
);

INSERT INTO questions (
    question_text, option_a, option_b,
    option_c, option_d, correct_option, created_by
)
SELECT
    'Which method is the entry point of a Java application?',
    'start()', 'run()', 'main()', 'init()',
    'C', user_id
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM questions
    WHERE question_text = 'Which method is the entry point of a Java application?'
);

INSERT INTO questions (
    question_text, option_a, option_b,
    option_c, option_d, correct_option, created_by
)
SELECT
    'Which data type stores true or false values?',
    'int', 'char', 'boolean', 'String',
    'C', user_id
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM questions
    WHERE question_text = 'Which data type stores true or false values?'
);

INSERT INTO questions (
    question_text, option_a, option_b,
    option_c, option_d, correct_option, created_by
)
SELECT
    'Which keyword creates an object in Java?',
    'class', 'new', 'this', 'static',
    'B', user_id
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM questions
    WHERE question_text = 'Which keyword creates an object in Java?'
);

INSERT INTO questions (
    question_text, option_a, option_b,
    option_c, option_d, correct_option, created_by
)
SELECT
    'Which collection does not allow duplicate elements?',
    'ArrayList', 'LinkedList', 'HashSet', 'Vector',
    'C', user_id
FROM users
WHERE email = 'admin@example.com'
AND NOT EXISTS (
    SELECT 1 FROM questions
    WHERE question_text = 'Which collection does not allow duplicate elements?'
);

-- Link all five questions to the Java Fundamentals exam.
INSERT INTO exam_questions (exam_id, question_id, marks)
SELECT e.exam_id, q.question_id, 2.00
FROM exams e
CROSS JOIN questions q
WHERE e.exam_name = 'Java Fundamentals'
AND q.question_text IN (
    'Which keyword is used to inherit a class in Java?',
    'Which method is the entry point of a Java application?',
    'Which data type stores true or false values?',
    'Which keyword creates an object in Java?',
    'Which collection does not allow duplicate elements?'
)
AND NOT EXISTS (
    SELECT 1
    FROM exam_questions eq
    WHERE eq.exam_id = e.exam_id
      AND eq.question_id = q.question_id
);
