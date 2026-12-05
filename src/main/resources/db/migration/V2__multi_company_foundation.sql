CREATE TABLE IF NOT EXISTS companies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(180) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_companies_slug UNIQUE (slug)
);

CREATE TABLE IF NOT EXISTS company_memberships (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_company_user UNIQUE (company_id, user_id),
    CONSTRAINT fk_membership_company FOREIGN KEY (company_id) REFERENCES companies(id),
    CONSTRAINT fk_membership_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_company_memberships_user ON company_memberships(user_id);
CREATE INDEX IF NOT EXISTS idx_company_memberships_company ON company_memberships(company_id);

ALTER TABLE products ADD COLUMN IF NOT EXISTS company_id BIGINT NULL;
CREATE INDEX IF NOT EXISTS idx_products_company ON products(company_id);

ALTER TABLE products
    ADD CONSTRAINT fk_products_company
    FOREIGN KEY (company_id) REFERENCES companies(id);
