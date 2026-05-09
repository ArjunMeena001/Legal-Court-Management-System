use legal_case_system;
CREATE TABLE CourtOfficers (
    officer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    designation VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    court_name VARCHAR(255) NOT NULL,
    assigned_case_id INT DEFAULT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE Cases (
    case_id INT PRIMARY KEY,
    case_title VARCHAR(255) NOT NULL,
    case_type VARCHAR(50) NOT NULL,
    description TEXT,
    filing_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) DEFAULT 'Under Review', 
    next_hearing_date DATE,
    client_id INT NOT NULL,
    lawyer_id INT,
    court_officer_id INT,
    FOREIGN KEY (client_id) REFERENCES Users(ID),
    FOREIGN KEY (lawyer_id) REFERENCES Users(ID),
    FOREIGN KEY (court_officer_id) REFERENCES CourtOfficers(officer_id)
);
Alter table Cases add Ducument varchar(255) default'not uploacasesd';

CREATE TABLE Documents (
    document_id INT AUTO_INCREMENT PRIMARY KEY,
    case_id INT NOT NULL,
    document_name VARCHAR(255) NOT NULL,
    document_type VARCHAR(50),
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    document_image LONGBLOB, 
    FOREIGN KEY (case_id) REFERENCES Cases(case_id)
);


CREATE TABLE Notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    case_id INT, 
    send_by INT NOT NULL,
    send_by_role ENUM('System', 'Client', 'Lawyer', 'CourtOfficer') NOT NULL, 
    receive_by INT NOT NULL, 
    receive_by_role ENUM('Client', 'Lawyer', 'CourtOfficer') NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, 
    FOREIGN KEY (case_id) REFERENCES Cases(case_id),
    FOREIGN KEY (send_by) REFERENCES Users(ID),
    FOREIGN KEY (receive_by) REFERENCES Users(ID)
);
  drop table Fees;

CREATE TABLE Fees (
    fee_id INT AUTO_INCREMENT PRIMARY KEY,        
    case_id INT NOT NULL,                          
    lawyer_id INT NOT NULL,                       
    client_id INT NOT NULL,                      
    fee_amount DECIMAL(10, 2) NOT NULL,           
    payment_status ENUM('UnPaid', 'Paid') DEFAULT 'UnPaid',
    payment_date DATE DEFAULT NULL,               
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (case_id) REFERENCES Cases(case_id),
    FOREIGN KEY (lawyer_id) REFERENCES Lawyer(lawyer_id),
    FOREIGN KEY (client_id) REFERENCES clientdetails(client_id)
);
CREATE TABLE Fees (
    fees_id INT AUTO_INCREMENT PRIMARY KEY, -- Unique identifier for fees
    case_id INT NOT NULL,                  -- Foreign key to Cases table
    lawyer_id INT NOT NULL,                -- Foreign key to Lawyers table
    client_id INT NOT NULL,                -- Foreign key to Clients table
    total_amount DECIMAL(10,2) NOT NULL,   -- Total fee amount for the case
    paid_amount DECIMAL(10,2) DEFAULT 0,   -- Amount paid by the client
    due_amount AS (total_amount - paid_amount) PERSISTENT, -- Calculated due amount
    payment_status ENUM('Paid', 'Pending', 'Unpaid') GENERATED ALWAYS AS (
        CASE 
            WHEN paid_amount = total_amount THEN 'Paid'
            WHEN paid_amount > 0 AND paid_amount < total_amount THEN 'Pending'
            ELSE 'Unpaid'
        END
    ) STORED,                             -- Payment status based on paid and due amount
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, -- Record creation timestamp
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, -- Last update timestamp
    FOREIGN KEY (case_id) REFERENCES Cases(case_id) ON DELETE CASCADE,
    FOREIGN KEY (lawyer_id) REFERENCES Lawyers(lawyer_id) ON DELETE CASCADE,
    FOREIGN KEY (client_id) REFERENCES Clients(client_id) ON DELETE CASCADE
);
