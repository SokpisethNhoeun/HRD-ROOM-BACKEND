INSERT INTO subject_details (subject_id, user_id)
SELECT subject_id, '5ea32efa-d6fe-4822-8c5b-4d7302afd246'::UUID
FROM subjects
WHERE is_deleted = false
  -- Skip subjects already assigned to this user
  AND NOT EXISTS (
    SELECT 1
    FROM subject_details
    WHERE subject_details.subject_id = subjects.subject_id
      AND subject_details.user_id = '5ea32efa-d6fe-4822-8c5b-4d7302afd246'::UUID
);