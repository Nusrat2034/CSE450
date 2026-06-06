-- =============================================================
-- Paperflow CMS — Dummy Data
-- Target DB : PostgreSQL  (database: paperflow)
-- Usage     : psql -U paperflow -d paperflow -f dummydata.sql
--
-- Passwords are stored in plain text (prototype only — no BCrypt).
-- All passwords are: password123
--
-- Run order matches FK dependency:
--   users → user_roles → conferences → papers
--   → conference_invitations → assignments → reviews
-- =============================================================

-- -------------------------------------------------------------
-- USERS
-- 1 Chair, 2 Reviewers, 2 Authors
-- -------------------------------------------------------------
INSERT INTO users (id, email, password, full_name, affiliation, country, email_verified)
VALUES
  ('u-0001-0000-0000-0000-000000000001', 'chair1@univ.edu',     'password123', 'Alice Chen',      'MIT',           'USA',          true),
  ('u-0002-0000-0000-0000-000000000002', 'reviewer1@univ.edu',  'password123', 'Bob Smith',       'Stanford',      'USA',          true),
  ('u-0003-0000-0000-0000-000000000003', 'reviewer2@univ.edu',  'password123', 'Carol White',     'Oxford',        'UK',           true),
  ('u-0004-0000-0000-0000-000000000004', 'author1@univ.edu',    'password123', 'David Lee',       'CMU',           'USA',          true),
  ('u-0005-0000-0000-0000-000000000005', 'author2@univ.edu',    'password123', 'Eva Martinez',    'ETH Zurich',    'Switzerland',  true)
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------
-- USER_ROLES   (ElementCollection — one row per role per user)
-- -------------------------------------------------------------
INSERT INTO user_roles (user_id, role)
VALUES
  ('u-0001-0000-0000-0000-000000000001', 'CHAIR'),
  ('u-0002-0000-0000-0000-000000000002', 'REVIEWER'),
  ('u-0003-0000-0000-0000-000000000003', 'REVIEWER'),
  ('u-0004-0000-0000-0000-000000000004', 'AUTHOR'),
  ('u-0005-0000-0000-0000-000000000005', 'AUTHOR')
ON CONFLICT DO NOTHING;

-- -------------------------------------------------------------
-- CONFERENCES
-- -------------------------------------------------------------
INSERT INTO conferences (id, title, acronym, research_area, start_date, end_date, venue, status, submission_deadline, chair_id)
VALUES
  (
    'c-0001-0000-0000-0000-000000000001',
    'International Conference on Machine Learning 2026',
    'ICML 2026',
    'Machine Learning',
    '2026-07-15 09:00:00+00',
    '2026-07-20 18:00:00+00',
    'Vienna, Austria',
    'OPEN',
    '2026-04-01 23:59:59+00',
    'u-0001-0000-0000-0000-000000000001'
  ),
  (
    'c-0002-0000-0000-0000-000000000002',
    'Conference on Neural Information Processing Systems 2026',
    'NeurIPS 2026',
    'Deep Learning',
    '2026-12-01 09:00:00+00',
    '2026-12-07 18:00:00+00',
    'Vancouver, Canada',
    'OPEN',
    '2026-06-01 23:59:59+00',
    'u-0001-0000-0000-0000-000000000001'
  )
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------
-- PAPERS
-- 2 per conference, submitted by the two authors
-- -------------------------------------------------------------
INSERT INTO papers (id, conference_id, created_by, title, abstract, research_area, status, file_url, created_at)
VALUES
  (
    'p-0001-0000-0000-0000-000000000001',
    'c-0001-0000-0000-0000-000000000001',
    'u-0004-0000-0000-0000-000000000004',
    'Improving Transformer Robustness for Low-Resource Languages',
    'We propose a multi-task training strategy that significantly improves transformer model robustness on low-resource NLP benchmarks without additional labelled data.',
    'Machine Learning',
    'UNDER_REVIEW',
    NULL,
    '2026-03-10 12:00:00+00'
  ),
  (
    'p-0002-0000-0000-0000-000000000002',
    'c-0001-0000-0000-0000-000000000001',
    'u-0005-0000-0000-0000-000000000005',
    'Graph Neural Routing for Adaptive Traffic Optimization',
    'This paper presents a graph neural network framework for real-time adaptive traffic routing, demonstrating 23% latency reduction in simulated urban environments.',
    'Machine Learning',
    'SUBMITTED',
    NULL,
    '2026-03-12 14:30:00+00'
  ),
  (
    'p-0003-0000-0000-0000-000000000003',
    'c-0002-0000-0000-0000-000000000002',
    'u-0004-0000-0000-0000-000000000004',
    'Privacy-Preserving Federated Learning in Clinical AI',
    'We introduce a differentially-private federated learning protocol for clinical decision-support systems, evaluated on three hospital datasets.',
    'Deep Learning',
    'ACCEPTED',
    NULL,
    '2026-05-01 09:15:00+00'
  ),
  (
    'p-0004-0000-0000-0000-000000000004',
    'c-0002-0000-0000-0000-000000000002',
    'u-0005-0000-0000-0000-000000000005',
    'Contrastive Self-Supervised Learning for Medical Image Segmentation',
    'A self-supervised contrastive approach that achieves near-supervised accuracy on medical image segmentation tasks using only 5% labelled samples.',
    'Deep Learning',
    'REVISION_REQUIRED',
    NULL,
    '2026-05-03 11:00:00+00'
  )
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------
-- CONFERENCE_INVITATIONS
-- Both reviewers invited to both conferences
-- -------------------------------------------------------------
INSERT INTO conference_invitations (id, conference_id, role, email, user_id, status, created_at)
VALUES
  ('ci-001-0000-0000-0000-000000000001', 'c-0001-0000-0000-0000-000000000001', 'REVIEWER', 'reviewer1@univ.edu', 'u-0002-0000-0000-0000-000000000002', 'INVITED', '2026-03-01 10:00:00+00'),
  ('ci-002-0000-0000-0000-000000000002', 'c-0001-0000-0000-0000-000000000001', 'REVIEWER', 'reviewer2@univ.edu', 'u-0003-0000-0000-0000-000000000003', 'INVITED', '2026-03-01 10:05:00+00'),
  ('ci-003-0000-0000-0000-000000000003', 'c-0002-0000-0000-0000-000000000002', 'REVIEWER', 'reviewer1@univ.edu', 'u-0002-0000-0000-0000-000000000002', 'INVITED', '2026-04-15 10:00:00+00'),
  ('ci-004-0000-0000-0000-000000000004', 'c-0002-0000-0000-0000-000000000002', 'REVIEWER', 'reviewer2@univ.edu', 'u-0003-0000-0000-0000-000000000003', 'INVITED', '2026-04-15 10:05:00+00')
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------
-- ASSIGNMENTS
-- p1 → reviewer1, p2 → reviewer2, p3 → reviewer1, p4 → reviewer2
-- -------------------------------------------------------------
INSERT INTO assignments (id, paper_id, reviewer_id, status, deadline, created_at)
VALUES
  (
    'a-0001-0000-0000-0000-000000000001',
    'p-0001-0000-0000-0000-000000000001',
    'u-0002-0000-0000-0000-000000000002',
    'REVIEW_SUBMITTED',
    '2026-05-01 23:59:59+00',
    '2026-03-20 08:00:00+00'
  ),
  (
    'a-0002-0000-0000-0000-000000000002',
    'p-0002-0000-0000-0000-000000000002',
    'u-0003-0000-0000-0000-000000000003',
    'ASSIGNED',
    '2026-05-01 23:59:59+00',
    '2026-03-20 08:05:00+00'
  ),
  (
    'a-0003-0000-0000-0000-000000000003',
    'p-0003-0000-0000-0000-000000000003',
    'u-0002-0000-0000-0000-000000000002',
    'REVIEW_SUBMITTED',
    '2026-07-01 23:59:59+00',
    '2026-05-10 08:00:00+00'
  ),
  (
    'a-0004-0000-0000-0000-000000000004',
    'p-0004-0000-0000-0000-000000000004',
    'u-0003-0000-0000-0000-000000000003',
    'REVIEW_SUBMITTED',
    '2026-07-01 23:59:59+00',
    '2026-05-10 08:05:00+00'
  )
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------
-- REVIEWS
-- Reviews for a1, a3, a4 (a2 is still ASSIGNED — pending)
-- -------------------------------------------------------------
INSERT INTO reviews (id, assignment_id, score, confidence, recommendation, comments, submitted_at)
VALUES
  (
    'r-0001-0000-0000-0000-000000000001',
    'a-0001-0000-0000-0000-000000000001',
    8,
    'HIGH',
    'ACCEPT',
    'Solid contribution. The multi-task training strategy is well-motivated and results are convincing across all benchmarks tested.',
    '2026-04-10 15:00:00+00'
  ),
  (
    'r-0002-0000-0000-0000-000000000002',
    'a-0003-0000-0000-0000-000000000003',
    9,
    'HIGH',
    'ACCEPT',
    'Excellent work on privacy-preserving federated learning. The differential privacy proof is rigorous and clinical evaluation is thorough.',
    '2026-06-05 11:30:00+00'
  ),
  (
    'r-0003-0000-0000-0000-000000000003',
    'a-0004-0000-0000-0000-000000000004',
    6,
    'MEDIUM',
    'REVISE',
    'Interesting approach but experiments are limited to a single modality. Please add comparisons with SimCLR and MoCo baselines and expand to CT scans.',
    '2026-06-06 09:45:00+00'
  )
ON CONFLICT (id) DO NOTHING;
