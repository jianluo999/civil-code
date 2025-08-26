-- Initial data for Learning Service
-- Basic achievements and knowledge points

-- Insert basic achievements
INSERT IGNORE INTO achievements (code, name, description, category, difficulty, points, requirements) VALUES
('FIRST_STEP', 'First Step', 'Complete your first learning activity', 'COMPLETION', 'BRONZE', 10, JSON_OBJECT('type', 'completion', 'count', 1)),
('EARLY_BIRD', 'Early Bird', 'Study for 7 consecutive days', 'STREAK', 'SILVER', 50, JSON_OBJECT('type', 'streak', 'days', 7)),
('PERFECTIONIST', 'Perfectionist', 'Achieve 100% accuracy in 10 activities', 'ACCURACY', 'GOLD', 100, JSON_OBJECT('type', 'accuracy', 'rate', 100, 'count', 10)),
('MARATHON_LEARNER', 'Marathon Learner', 'Study for 100 hours total', 'STUDY_TIME', 'PLATINUM', 200, JSON_OBJECT('type', 'study_time', 'hours', 100)),
('LEGAL_SCHOLAR', 'Legal Scholar', 'Master 50 knowledge points', 'COMPLETION', 'DIAMOND', 500, JSON_OBJECT('type', 'knowledge_mastery', 'count', 50)),
('SCENARIO_MASTER', 'Scenario Master', 'Complete 20 scenarios', 'COMPLETION', 'SILVER', 75, JSON_OBJECT('type', 'scenario_completion', 'count', 20)),
('CASE_ANALYST', 'Case Analyst', 'Study 30 legal cases', 'COMPLETION', 'SILVER', 80, JSON_OBJECT('type', 'case_study', 'count', 30)),
('WEEKEND_WARRIOR', 'Weekend Warrior', 'Study 4 weekends in a row', 'STREAK', 'BRONZE', 30, JSON_OBJECT('type', 'weekend_streak', 'count', 4)),
('KNOWLEDGE_SEEKER', 'Knowledge Seeker', 'Explore all legal categories', 'SPECIAL', 'GOLD', 150, JSON_OBJECT('type', 'category_exploration', 'all_categories', true)),
('COMMUNITY_HELPER', 'Community Helper', 'Help 10 other users', 'SPECIAL', 'SILVER', 60, JSON_OBJECT('type', 'community_help', 'count', 10));

-- Insert basic knowledge points
INSERT IGNORE INTO knowledge_points (code, name, description, category, difficulty, is_important, tags) VALUES
-- Civil Law General Principles
('CIVIL_CAPACITY', 'Civil Capacity', 'Understanding civil capacity and legal persons', 'Civil Law Basics', 'BEGINNER', TRUE, JSON_ARRAY('capacity', 'legal person', 'natural person')),
('CIVIL_RIGHTS', 'Civil Rights', 'Basic civil rights and obligations', 'Civil Law Basics', 'BEGINNER', TRUE, JSON_ARRAY('rights', 'obligations', 'legal relationship')),
('LEGAL_ACTS', 'Legal Acts', 'Civil legal acts and their validity', 'Civil Law Basics', 'INTERMEDIATE', TRUE, JSON_ARRAY('legal acts', 'validity', 'effectiveness')),
('AGENCY', 'Agency Law', 'Agency relationships and representation', 'Civil Law Basics', 'INTERMEDIATE', FALSE, JSON_ARRAY('agency', 'representation', 'authority')),
('LIMITATION_PERIOD', 'Limitation Period', 'Statute of limitations in civil law', 'Civil Law Basics', 'INTERMEDIATE', TRUE, JSON_ARRAY('limitation', 'prescription', 'time limit')),

-- Contract Law
('CONTRACT_FORMATION', 'Contract Formation', 'How contracts are formed', 'Contract Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('contract', 'formation', 'offer', 'acceptance')),
('CONTRACT_PERFORMANCE', 'Contract Performance', 'Performance of contractual obligations', 'Contract Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('performance', 'obligations', 'breach')),
('CONTRACT_BREACH', 'Contract Breach', 'Breach of contract and remedies', 'Contract Law', 'ADVANCED', TRUE, JSON_ARRAY('breach', 'remedies', 'damages')),
('CONTRACT_TERMINATION', 'Contract Termination', 'Ways to terminate contracts', 'Contract Law', 'INTERMEDIATE', FALSE, JSON_ARRAY('termination', 'cancellation', 'rescission')),

-- Property Law
('OWNERSHIP', 'Ownership Rights', 'Property ownership and rights', 'Property Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('ownership', 'property rights', 'real estate')),
('MORTGAGE', 'Mortgage Rights', 'Mortgage and security interests', 'Property Law', 'ADVANCED', TRUE, JSON_ARRAY('mortgage', 'security', 'collateral')),
('EASEMENTS', 'Easements', 'Easements and servitudes', 'Property Law', 'ADVANCED', FALSE, JSON_ARRAY('easement', 'servitude', 'land use')),

-- Family Law
('MARRIAGE', 'Marriage Law', 'Marriage formation and dissolution', 'Family Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('marriage', 'divorce', 'family')),
('PARENT_CHILD', 'Parent-Child Relations', 'Legal relationships between parents and children', 'Family Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('parent', 'child', 'custody')),
('INHERITANCE', 'Inheritance Law', 'Inheritance and succession', 'Family Law', 'ADVANCED', TRUE, JSON_ARRAY('inheritance', 'succession', 'will')),

-- Tort Law
('TORT_LIABILITY', 'Tort Liability', 'General principles of tort liability', 'Tort Law', 'INTERMEDIATE', TRUE, JSON_ARRAY('tort', 'liability', 'negligence')),
('DAMAGES', 'Damages', 'Calculation and types of damages', 'Tort Law', 'ADVANCED', TRUE, JSON_ARRAY('damages', 'compensation', 'harm')),
('PRODUCT_LIABILITY', 'Product Liability', 'Liability for defective products', 'Tort Law', 'ADVANCED', FALSE, JSON_ARRAY('product', 'defect', 'consumer protection'));

-- Create some sample learning records for the demo users
INSERT IGNORE INTO learning_records (user_id, content_type, content_id, content_title, study_date, study_duration, completion_rate, score, max_score, is_completed, difficulty, knowledge_points)
SELECT u.id, 'SCENARIO', 1, 'Parking Lot Dispute', CURDATE(), 900, 85.00, 85, 100, TRUE, 'INTERMEDIATE', JSON_ARRAY('OWNERSHIP', 'PROPERTY_RIGHTS')
FROM users u WHERE u.username = 'zhangsan'
UNION ALL
SELECT u.id, 'CASE', 1, 'Contract Breach Case', CURDATE() - INTERVAL 1 DAY, 1200, 100.00, 95, 100, TRUE, 'ADVANCED', JSON_ARRAY('CONTRACT_BREACH', 'DAMAGES')
FROM users u WHERE u.username = 'lisi'
UNION ALL
SELECT u.id, 'ARTICLE', 1, 'Civil Capacity Introduction', CURDATE() - INTERVAL 2 DAY, 600, 90.00, 88, 100, TRUE, 'BEGINNER', JSON_ARRAY('CIVIL_CAPACITY')
FROM users u WHERE u.username = 'wangwu';

-- Assign first achievement to users who completed activities
INSERT IGNORE INTO user_achievements (user_id, achievement_id, progress, max_progress)
SELECT u.id, a.id, 100, 100
FROM users u, achievements a 
WHERE u.username IN ('zhangsan', 'lisi', 'wangwu') AND a.code = 'FIRST_STEP';

-- Create sample study plans
INSERT IGNORE INTO study_plans (user_id, title, description, target_duration, start_date, end_date, total_modules, daily_goal)
SELECT u.id, 'Civil Law Fundamentals', 'Basic understanding of civil law principles', 30, CURDATE(), CURDATE() + INTERVAL 30 DAY, 10, 45
FROM users u WHERE u.username = 'zhangsan'
UNION ALL
SELECT u.id, 'Contract Law Mastery', 'Advanced study of contract law', 60, CURDATE(), CURDATE() + INTERVAL 60 DAY, 15, 60
FROM users u WHERE u.username = 'lisi'
UNION ALL
SELECT u.id, 'Comprehensive Legal Education', 'Complete civil law curriculum', 90, CURDATE(), CURDATE() + INTERVAL 90 DAY, 25, 90
FROM users u WHERE u.username = 'wangwu';

-- Create user knowledge point tracking
INSERT IGNORE INTO user_knowledge_points (user_id, knowledge_point_id, mastery_level, study_count, last_studied, average_score, time_spent)
SELECT u.id, kp.id, 75, 3, CURDATE(), 85.00, 1800
FROM users u, knowledge_points kp 
WHERE u.username = 'zhangsan' AND kp.code IN ('CIVIL_CAPACITY', 'OWNERSHIP')
UNION ALL
SELECT u.id, kp.id, 90, 5, CURDATE() - INTERVAL 1 DAY, 92.00, 3000
FROM users u, knowledge_points kp 
WHERE u.username = 'lisi' AND kp.code IN ('CONTRACT_FORMATION', 'CONTRACT_BREACH', 'DAMAGES')
UNION ALL
SELECT u.id, kp.id, 85, 4, CURDATE() - INTERVAL 2 DAY, 88.00, 2400
FROM users u, knowledge_points kp 
WHERE u.username = 'wangwu' AND kp.code IN ('CIVIL_CAPACITY', 'CIVIL_RIGHTS', 'LEGAL_ACTS', 'CONTRACT_FORMATION');