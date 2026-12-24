
USE online_examination_system;

DELIMITER //

-- Prevent inserting answers after submission
CREATE TRIGGER prevent_answer_insert_after_submission
BEFORE INSERT ON attempt_answers
FOR EACH ROW
BEGIN
    DECLARE attempt_status VARCHAR(20);

    SELECT status INTO attempt_status
    FROM attempts
    WHERE attempt_id = NEW.attempt_id;

    IF attempt_status <> 'IN_PROGRESS' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Cannot add answers to a submitted exam.';
    END IF;
END//

-- Prevent updating answers after submission
CREATE TRIGGER prevent_answer_update_after_submission
BEFORE UPDATE ON attempt_answers
FOR EACH ROW
BEGIN
    DECLARE old_attempt_status VARCHAR(20);
    DECLARE new_attempt_status VARCHAR(20);

    SELECT status INTO old_attempt_status
    FROM attempts
    WHERE attempt_id = OLD.attempt_id;

    SELECT status INTO new_attempt_status
    FROM attempts
    WHERE attempt_id = NEW.attempt_id;

    IF old_attempt_status <> 'IN_PROGRESS'
       OR new_attempt_status <> 'IN_PROGRESS' THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Cannot modify answers after exam submission.';
    END IF;
END//

-- Prevent deleting answers after submission
CREATE TRIGGER prevent_answer_delete_after_submission
BEFORE DELETE ON attempt_answers
FOR EACH ROW
BEGIN
    DECLARE attempt_status VARCHAR(20);

    SELECT status INTO attempt_status
    FROM attempts
    WHERE attempt_id = OLD.attempt_id;

    IF attempt_status <> 'IN_PROGRESS' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
            'Cannot delete answers from a submitted exam.';
    END IF;
END//

DELIMITER ;
