

IF DB_ID(N'NSAC_system') IS NULL
BEGIN
    EXEC(N'CREATE DATABASE [NSAC_system]');
END
GO

USE [NSAC_system];
GO

IF OBJECT_ID(N'university', N'U') IS NULL
BEGIN
    CREATE TABLE university (
        university_key          VARCHAR(20)   NOT NULL,
        name                    VARCHAR(150)  NOT NULL,
        country                 VARCHAR(80)   NOT NULL,
        local_time_zone         VARCHAR(50)   NOT NULL,
        annual_credit_allowance NUMERIC(12,2) NOT NULL DEFAULT (0)
            CHECK (annual_credit_allowance >= 0),
        commanding_blocked      BIT           NOT NULL DEFAULT (0),

        CONSTRAINT pk_university PRIMARY KEY (university_key)
    );
END
GO


-- Multivalued attribute: approved_ip_addresses
IF OBJECT_ID(N'university_approved_ip', N'U') IS NULL
BEGIN
    -- Multivalued attribute: approved_ip_addresses
    CREATE TABLE university_approved_ip (
        university_key VARCHAR(20) NOT NULL,
        ip_address     VARCHAR(45) NOT NULL,

        CONSTRAINT pk_university_approved_ip PRIMARY KEY (university_key, ip_address),
        CONSTRAINT fk_approvedip_university FOREIGN KEY (university_key) REFERENCES university (university_key) ON DELETE CASCADE
    );
END
GO


IF OBJECT_ID(N'operator', N'U') IS NULL
BEGIN
    CREATE TABLE [operator] (
        operator_id    INT IDENTITY(1,1) NOT NULL,
        university_key VARCHAR(20)       NOT NULL,
        name           VARCHAR(100)      NOT NULL,
        email          VARCHAR(150)      NOT NULL,
        phone          VARCHAR(30)       NULL,
        role           VARCHAR(50)       NOT NULL,

        CONSTRAINT pk_operator PRIMARY KEY (operator_id),
        CONSTRAINT uq_operator_email UNIQUE (email),
        CONSTRAINT fk_operator_university FOREIGN KEY (university_key) REFERENCES university (university_key)
    );
END
GO


IF OBJECT_ID(N'satellite', N'U') IS NULL
BEGIN
    CREATE TABLE satellite (
        satellite_id     INT IDENTITY(1,1) NOT NULL,
        university_key   VARCHAR(20)       NOT NULL,
        name             VARCHAR(100)      NOT NULL,
        data_rate        NUMERIC(12,3)     NOT NULL CHECK (data_rate > 0),
        mission_priority INT               NOT NULL DEFAULT (0)
            CHECK (mission_priority >= 0),
        launch_date      DATE              NULL,
        priority_boost   INT               NOT NULL DEFAULT (0)
            CHECK (priority_boost >= 0),
        mission_type     VARCHAR(60)       NOT NULL,

        CONSTRAINT pk_satellite PRIMARY KEY (satellite_id),
        CONSTRAINT fk_satellite_university FOREIGN KEY (university_key) REFERENCES university (university_key)
    );
END
GO


IF OBJECT_ID(N'shared_data', N'U') IS NULL
BEGIN
    CREATE TABLE shared_data (
        shared_data_id INT IDENTITY(1,1) NOT NULL,
        university_key VARCHAR(20)       NOT NULL,
        title          VARCHAR(200)      NOT NULL,
        data_type      VARCHAR(60)       NOT NULL,
        published_at   DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),

        CONSTRAINT pk_shared_data PRIMARY KEY (shared_data_id),
        CONSTRAINT fk_shareddata_university FOREIGN KEY (university_key) REFERENCES university (university_key)
    );
END
GO


IF OBJECT_ID(N'frequency_band', N'U') IS NULL
BEGIN
    CREATE TABLE frequency_band (
        frequency_band_id INT IDENTITY(1,1) NOT NULL,
        band_name         VARCHAR(40)       NOT NULL,
        band_range        VARCHAR(60)       NOT NULL, -- ERD attribute: range

        CONSTRAINT pk_frequency_band PRIMARY KEY (frequency_band_id),
        CONSTRAINT uq_frequency_band_name UNIQUE (band_name)
    );
END
GO


IF OBJECT_ID(N'ground_station', N'U') IS NULL
BEGIN
    CREATE TABLE ground_station (
        ground_station_id INT IDENTITY(1,1) NOT NULL,
        name              VARCHAR(100)      NOT NULL,
        latitude          NUMERIC(9,6)      NOT NULL
            CHECK (latitude BETWEEN -90 AND 90),
        longitude         NUMERIC(9,6)      NOT NULL
            CHECK (longitude BETWEEN -180 AND 180),
        status            VARCHAR(30)       NOT NULL DEFAULT ('active'),
        capacity          INT               NOT NULL CHECK (capacity > 0),

        CONSTRAINT pk_ground_station PRIMARY KEY (ground_station_id),
        CONSTRAINT uq_ground_station_name UNIQUE (name)
    );
END
GO


-- Many-to-many: GROUND_STATION supports FREQUENCY_BAND
IF OBJECT_ID(N'supports', N'U') IS NULL
BEGIN
    -- Many-to-many: GROUND_STATION supports FREQUENCY_BAND
    CREATE TABLE supports (
        ground_station_id INT NOT NULL,
        frequency_band_id INT NOT NULL,

        CONSTRAINT pk_supports PRIMARY KEY (ground_station_id, frequency_band_id),
        CONSTRAINT fk_supports_station FOREIGN KEY (ground_station_id) REFERENCES ground_station (ground_station_id) ON DELETE CASCADE,
        CONSTRAINT fk_supports_band FOREIGN KEY (frequency_band_id) REFERENCES frequency_band (frequency_band_id)
    );
END
GO


IF OBJECT_ID(N'frequency_license', N'U') IS NULL
BEGIN
    CREATE TABLE frequency_license (
        frequency_license_id INT IDENTITY(1,1) NOT NULL,
        satellite_id         INT               NOT NULL,
        frequency_band_id    INT               NOT NULL,
        frequency            NUMERIC(14,6)     NOT NULL CHECK (frequency > 0),
        valid_from           DATE              NOT NULL,
        valid_to             DATE              NOT NULL,
        status               VARCHAR(30)       NOT NULL DEFAULT ('pending'),
        CHECK (valid_to > valid_from),

        CONSTRAINT pk_frequency_license PRIMARY KEY (frequency_license_id),
        CONSTRAINT fk_license_satellite FOREIGN KEY (satellite_id) REFERENCES satellite (satellite_id) ON DELETE CASCADE,
        CONSTRAINT fk_license_band FOREIGN KEY (frequency_band_id) REFERENCES frequency_band (frequency_band_id)
    );
END
GO


IF OBJECT_ID(N'tle', N'U') IS NULL
BEGIN
    CREATE TABLE tle (
        tle_id        INT IDENTITY(1,1) NOT NULL,
        satellite_id  INT               NOT NULL,
        line1         VARCHAR(69)       NOT NULL,
        line2         VARCHAR(69)       NOT NULL,
        epoch         DATETIME2(0)      NOT NULL,
        downloaded_at DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),

        CONSTRAINT pk_tle PRIMARY KEY (tle_id),
        CONSTRAINT uq_tle_satellite_epoch UNIQUE (satellite_id, epoch),
        CONSTRAINT fk_tle_satellite FOREIGN KEY (satellite_id) REFERENCES satellite (satellite_id) ON DELETE CASCADE
    );
END
GO


IF OBJECT_ID(N'emergency', N'U') IS NULL
BEGIN
    CREATE TABLE emergency (
        emergency_id INT IDENTITY(1,1) NOT NULL,
        satellite_id INT               NOT NULL,
        activated_at DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),
        -- Derived: expires_at = activated_at + 24 hours (calculate in the app)
        approved_by  VARCHAR(100)      NOT NULL,

        CONSTRAINT pk_emergency PRIMARY KEY (emergency_id),
        CONSTRAINT fk_emergency_satellite FOREIGN KEY (satellite_id) REFERENCES satellite (satellite_id) ON DELETE CASCADE
    );
END
GO


IF OBJECT_ID(N'contact_request', N'U') IS NULL
BEGIN
    CREATE TABLE contact_request (
        request_id         INT IDENTITY(1,1) NOT NULL,
        operator_id        INT               NOT NULL,
        satellite_id       INT               NOT NULL,
        min_passes_per_day INT               NOT NULL
            CHECK (min_passes_per_day >= 0),
        min_duration_seconds INT             NOT NULL
            CHECK (min_duration_seconds > 0),
        submitted_at       DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),
        outcome            VARCHAR(30)       NOT NULL DEFAULT ('pending'),
        rejection_reason   NVARCHAR(MAX)     NULL,
        -- Derived: frozen (calculate in the app)

        CONSTRAINT pk_contact_request PRIMARY KEY (request_id),
        CONSTRAINT fk_request_satellite FOREIGN KEY (satellite_id) REFERENCES satellite (satellite_id),
        CONSTRAINT fk_request_operator FOREIGN KEY (operator_id) REFERENCES [operator] (operator_id)
    );
END
GO


IF OBJECT_ID(N'pass', N'U') IS NULL
BEGIN
    CREATE TABLE [pass] (
        pass_id           INT IDENTITY(1,1) NOT NULL,
        satellite_id      INT               NOT NULL,
        ground_station_id INT               NOT NULL,
        start_time        DATETIME2(0)      NOT NULL,
        end_time          DATETIME2(0)      NOT NULL,
        weather_risk      VARCHAR(20)       NULL,
        CHECK (end_time > start_time),
        -- Derived: pass_date = CAST(start_time AS DATE)

        CONSTRAINT pk_pass PRIMARY KEY (pass_id),
        CONSTRAINT uq_pass_sat_station_start UNIQUE (satellite_id, ground_station_id, start_time),
        CONSTRAINT fk_pass_satellite FOREIGN KEY (satellite_id) REFERENCES satellite (satellite_id) ON DELETE CASCADE,
        CONSTRAINT fk_pass_station FOREIGN KEY (ground_station_id) REFERENCES ground_station (ground_station_id)
    );
END
GO


-- Many-to-many: CONTACT_REQUEST targets PASS (relationship attribute: mandatory_flag)
IF OBJECT_ID(N'targets', N'U') IS NULL
BEGIN
    -- Many-to-many: CONTACT_REQUEST targets PASS (relationship attribute: mandatory_flag)
    CREATE TABLE targets (
        request_id     INT NOT NULL,
        pass_id        INT NOT NULL,
        mandatory_flag BIT NOT NULL DEFAULT (0),

        CONSTRAINT pk_targets PRIMARY KEY (request_id, pass_id),
        CONSTRAINT fk_targets_request FOREIGN KEY (request_id) REFERENCES contact_request (request_id) ON DELETE CASCADE,
        CONSTRAINT fk_targets_pass FOREIGN KEY (pass_id) REFERENCES [pass] (pass_id) ON DELETE CASCADE
    );
END
GO


IF OBJECT_ID(N'contact', N'U') IS NULL
BEGIN
    CREATE TABLE contact (
        contact_id       INT IDENTITY(1,1) NOT NULL,
        pass_id          INT               NOT NULL,
        request_id       INT               NULL,
        start_time       DATETIME2(0)      NOT NULL,
        end_time         DATETIME2(0)      NOT NULL,
        status           VARCHAR(30)       NOT NULL DEFAULT ('scheduled'),
        is_successful    BIT               NULL,
        failure_cause    NVARCHAR(MAX)     NULL,
        is_replacement   BIT               NOT NULL DEFAULT (0),
        weather_decision VARCHAR(30)       NULL,
        CHECK (end_time > start_time),

        CONSTRAINT pk_contact PRIMARY KEY (contact_id),
        CONSTRAINT fk_contact_pass FOREIGN KEY (pass_id) REFERENCES [pass] (pass_id),
        CONSTRAINT fk_contact_request FOREIGN KEY (request_id) REFERENCES contact_request (request_id)
    );
END
GO


IF OBJECT_ID(N'conflict', N'U') IS NULL
BEGIN
    CREATE TABLE [conflict] (
        conflict_id         INT IDENTITY(1,1) NOT NULL,
        detected_at         DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),
        resolution          NVARCHAR(MAX)     NULL,
        winner_satellite_id INT               NOT NULL,
        loser_satellite_id  INT               NOT NULL,
        CHECK (winner_satellite_id <> loser_satellite_id),

        CONSTRAINT pk_conflict PRIMARY KEY (conflict_id),
        CONSTRAINT fk_conflict_winner FOREIGN KEY (winner_satellite_id) REFERENCES satellite (satellite_id),
        CONSTRAINT fk_conflict_loser FOREIGN KEY (loser_satellite_id) REFERENCES satellite (satellite_id)
    );
END
GO


-- Many-to-many: CONFLICT involves CONTACT_REQUEST.
-- The rule requiring at least two requests per conflict is checked by the app.
IF OBJECT_ID(N'involves', N'U') IS NULL
BEGIN
    -- Many-to-many: CONFLICT involves CONTACT_REQUEST.
    -- The rule requiring at least two requests per conflict is checked by the app.
    CREATE TABLE involves (
        conflict_id INT NOT NULL,
        request_id  INT NOT NULL,

        CONSTRAINT pk_involves PRIMARY KEY (conflict_id, request_id),
        CONSTRAINT fk_involves_conflict FOREIGN KEY (conflict_id) REFERENCES [conflict] (conflict_id) ON DELETE CASCADE,
        CONSTRAINT fk_involves_request FOREIGN KEY (request_id) REFERENCES contact_request (request_id)
    );
END
GO


IF OBJECT_ID(N'pass_plan', N'U') IS NULL
BEGIN
    CREATE TABLE pass_plan (
        pass_plan_id INT IDENTITY(1,1) NOT NULL,
        contact_id   INT               NOT NULL,
        sent_at      DATETIME2(0)      NULL,
        received_at  DATETIME2(0)      NULL,

        CONSTRAINT pk_pass_plan PRIMARY KEY (pass_plan_id),
        CONSTRAINT uq_pass_plan_contact UNIQUE (contact_id),
        CONSTRAINT fk_passplan_contact FOREIGN KEY (contact_id) REFERENCES contact (contact_id) ON DELETE CASCADE
    );
END
GO


-- Multivalued attribute: pointing_angles
IF OBJECT_ID(N'pass_plan_angle', N'U') IS NULL
BEGIN
    -- Multivalued attribute: pointing_angles
    CREATE TABLE pass_plan_angle (
        pass_plan_id   INT           NOT NULL,
        angle_sequence INT           NOT NULL CHECK (angle_sequence >= 1),
        pointing_angle NUMERIC(7,3)  NOT NULL,

        CONSTRAINT pk_pass_plan_angle PRIMARY KEY (pass_plan_id, angle_sequence),
        CONSTRAINT fk_planangle_plan FOREIGN KEY (pass_plan_id) REFERENCES pass_plan (pass_plan_id) ON DELETE CASCADE
    );
END
GO


-- Multivalued attribute: planned_commands
IF OBJECT_ID(N'pass_plan_command', N'U') IS NULL
BEGIN
    -- Multivalued attribute: planned_commands
    CREATE TABLE pass_plan_command (
        pass_plan_id     INT           NOT NULL,
        command_sequence INT           NOT NULL CHECK (command_sequence >= 1),
        planned_command  NVARCHAR(MAX) NOT NULL,

        CONSTRAINT pk_pass_plan_command PRIMARY KEY (pass_plan_id, command_sequence),
        CONSTRAINT fk_plancommand_plan FOREIGN KEY (pass_plan_id) REFERENCES pass_plan (pass_plan_id) ON DELETE CASCADE
    );
END
GO


IF OBJECT_ID(N'telemetry_file', N'U') IS NULL
BEGIN
    CREATE TABLE telemetry_file (
        telemetry_file_id INT IDENTITY(1,1) NOT NULL,
        contact_id        INT               NOT NULL,
        file_name         VARCHAR(255)      NOT NULL,
        file_size         BIGINT            NOT NULL CHECK (file_size >= 0),
        received_at       DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),
        -- Derived: expiry_date = received_at + retention period (calculate in app)

        CONSTRAINT pk_telemetry_file PRIMARY KEY (telemetry_file_id),
        CONSTRAINT uq_telemetry_contact_file UNIQUE (contact_id, file_name),
        CONSTRAINT fk_telemetry_contact FOREIGN KEY (contact_id) REFERENCES contact (contact_id)
    );
END
GO


IF OBJECT_ID(N'command', N'U') IS NULL
BEGIN
    CREATE TABLE [command] (
        command_id          INT IDENTITY(1,1) NOT NULL,
        operator_id         INT               NOT NULL,
        contact_id          INT               NULL,
        target_satellite_id INT               NOT NULL,
        command_text        NVARCHAR(MAX)     NOT NULL,
        source_ip           VARCHAR(45)       NOT NULL,
        signature           NVARCHAR(MAX)     NOT NULL,
        confirmed           BIT               NOT NULL DEFAULT (0),
        logged_at           DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),

        CONSTRAINT pk_command PRIMARY KEY (command_id),
        CONSTRAINT fk_command_target_satellite FOREIGN KEY (target_satellite_id) REFERENCES satellite (satellite_id),
        CONSTRAINT fk_command_operator FOREIGN KEY (operator_id) REFERENCES [operator] (operator_id),
        CONSTRAINT fk_command_contact FOREIGN KEY (contact_id) REFERENCES contact (contact_id)
    );
END
GO


IF OBJECT_ID(N'credit_transaction', N'U') IS NULL
BEGIN
    CREATE TABLE credit_transaction (
        credit_transaction_id INT IDENTITY(1,1) NOT NULL,
        university_key        VARCHAR(20)       NOT NULL,
        contact_id            INT               NULL,
        transaction_type      VARCHAR(30)       NOT NULL,
        amount                NUMERIC(12,2)     NOT NULL,
        transaction_date      DATETIME2(0)      NOT NULL DEFAULT (SYSUTCDATETIME()),

        CONSTRAINT pk_credit_transaction PRIMARY KEY (credit_transaction_id),
        CONSTRAINT fk_credit_university FOREIGN KEY (university_key) REFERENCES university (university_key),
        CONSTRAINT fk_credit_contact FOREIGN KEY (contact_id) REFERENCES contact (contact_id)
    );
END



GO





