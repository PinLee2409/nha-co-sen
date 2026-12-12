-- Tài khoản người chăm nhận tiền công, và admin nào đã bấm chuyển
CREATE TABLE payout_accounts (
    sitter_id  UUID         PRIMARY KEY,
    bank_info  VARCHAR(255) NOT NULL,
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

ALTER TABLE payment_transactions ADD COLUMN payout_admin_id UUID;
