-- Initial Data for Helpdesk System
USE helpdesk_db;

-- Insert Admin User (password: admin123 - SHA-256 hashed)
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin@helpdesk.com', 'System Administrator', 'ADMIN');

-- Insert Agent Users (password: agent123 - SHA-256 hashed)
INSERT INTO users (username, password, email, full_name, role) VALUES
('agent1', 'e19d5cd5af0378da05f63f891c7467af2f7ecd8f6e6f27eb2c4e4d2e6b6e8f1a', 'agent1@helpdesk.com', 'John Agent', 'AGENT'),
('agent2', 'e19d5cd5af0378da05f63f891c7467af2f7ecd8f6e6f27eb2c4e4d2e6b6e8f1a', 'agent2@helpdesk.com', 'Jane Agent', 'AGENT'),
('agent3', 'e19d5cd5af0378da05f63f891c7467af2f7ecd8f6e6f27eb2c4e4d2e6b6e8f1a', 'agent3@helpdesk.com', 'Bob Agent', 'AGENT');

-- Insert Regular Users (password: user123 - SHA-256 hashed)
INSERT INTO users (username, password, email, full_name, role) VALUES
('user1', '6ca13d52ca70c883e0f0bb101e425a89e8624de51db2d2392593af6a84118090', 'user1@example.com', 'Alice User', 'USER'),
('user2', '6ca13d52ca70c883e0f0bb101e425a89e8624de51db2d2392593af6a84118090', 'user2@example.com', 'Charlie User', 'USER'),
('user3', '6ca13d52ca70c883e0f0bb101e425a89e8624de51db2d2392593af6a84118090', 'user3@example.com', 'Diana User', 'USER');

-- Insert Sample Tickets
INSERT INTO tickets (user_id, agent_id, title, description, status, priority, category) VALUES
(5, 2, 'Cannot access my account', 'I am unable to login to my account. Getting error message.', 'IN_PROGRESS', 'HIGH', 'Account'),
(6, 2, 'Billing issue', 'My last invoice shows incorrect amount.', 'OPEN', 'MEDIUM', 'Billing'),
(7, 3, 'Software installation problem', 'Unable to install the required software on my computer.', 'RESOLVED', 'LOW', 'Technical'),
(5, NULL, 'Need help with report generation', 'How do I generate monthly reports?', 'OPEN', 'LOW', 'General'),
(6, 3, 'System is running slow', 'The application is very slow and freezing frequently.', 'IN_PROGRESS', 'URGENT', 'Technical');

-- Insert Sample Status History
INSERT INTO status_history (ticket_id, old_status, new_status, changed_by, comments) VALUES
(1, NULL, 'OPEN', 5, 'Ticket created'),
(1, 'OPEN', 'IN_PROGRESS', 2, 'Agent assigned and started working'),
(2, NULL, 'OPEN', 6, 'Ticket created'),
(3, NULL, 'OPEN', 7, 'Ticket created'),
(3, 'OPEN', 'IN_PROGRESS', 3, 'Investigating the issue'),
(3, 'IN_PROGRESS', 'RESOLVED', 3, 'Issue resolved. Software installed successfully'),
(4, NULL, 'OPEN', 5, 'Ticket created'),
(5, NULL, 'OPEN', 6, 'Ticket created'),
(5, 'OPEN', 'IN_PROGRESS', 3, 'Investigating performance issues');

-- Insert Sample Notifications
INSERT INTO notifications (user_id, ticket_id, message, type, is_read) VALUES
(5, 1, 'Your ticket #1 has been assigned to an agent', 'INFO', TRUE),
(2, 1, 'New ticket assigned: Cannot access my account', 'INFO', FALSE),
(6, 2, 'Your ticket #2 has been created successfully', 'SUCCESS', FALSE),
(7, 3, 'Your ticket #3 has been resolved', 'SUCCESS', TRUE),
(3, 3, 'New ticket assigned: Software installation problem', 'INFO', TRUE),
(5, 4, 'Your ticket #4 has been created successfully', 'SUCCESS', FALSE),
(6, 5, 'Your ticket #5 has been escalated to URGENT', 'WARNING', FALSE),
(3, 5, 'Ticket #5 priority changed to URGENT', 'WARNING', FALSE);

-- Note: Password hashes for reference:
-- admin123: 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- agent123: e19d5cd5af0378da05f63f891c7467af2f7ecd8f6e6f27eb2c4e4d2e6b6e8f1a
-- user123: 6ca13d52ca70c883e0f0bb101e425a89e8624de51db2d2392593af6a84118090