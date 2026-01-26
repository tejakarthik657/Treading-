-- V1__init_schema.sql
-- Initial schema creation for Trading Education Platform

-- Create UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    balance NUMERIC(19,2) NOT NULL DEFAULT 100000.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Companies table
CREATE TABLE companies (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sector VARCHAR(50),
    market_cap_billion NUMERIC(19,2),
    employees BIGINT,
    founded_year INTEGER,
    headquarters VARCHAR(100),
    website_url VARCHAR(255),
    logo_url VARCHAR(255),
    ceo_name VARCHAR(100),
    current_price NUMERIC(19,4) NOT NULL,
    pe_ratio NUMERIC(10,2),
    dividend_yield NUMERIC(5,2),
    weekly_high_52 NUMERIC(19,4),
    weekly_low_52 NUMERIC(19,4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Stock prices (OHLCV) table
CREATE TABLE stock_prices (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    open NUMERIC(19,4) NOT NULL,
    high NUMERIC(19,4) NOT NULL,
    low NUMERIC(19,4) NOT NULL,
    close NUMERIC(19,4) NOT NULL,
    volume BIGINT NOT NULL,
    price_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Live quotes table
CREATE TABLE live_quotes (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    bid NUMERIC(19,4) NOT NULL,
    ask NUMERIC(19,4) NOT NULL,
    last_price NUMERIC(19,4) NOT NULL,
    volume BIGINT NOT NULL,
    change NUMERIC(10,4),
    change_percent NUMERIC(10,4),
    last_update TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Orders table
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    order_type VARCHAR(50) NOT NULL,
    side VARCHAR(10) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    quantity NUMERIC(19,4) NOT NULL,
    limit_price NUMERIC(19,4),
    stop_price NUMERIC(19,4),
    filled_quantity NUMERIC(19,4),
    commission NUMERIC(19,4),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trades table
CREATE TABLE trades (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    entry_price NUMERIC(19,4) NOT NULL,
    exit_price NUMERIC(19,4),
    quantity NUMERIC(19,4) NOT NULL,
    profit_loss NUMERIC(19,4),
    profit_loss_percent NUMERIC(10,4),
    strategy_used VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP
);

-- Portfolio holdings table
CREATE TABLE portfolio_holdings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    quantity NUMERIC(19,4) NOT NULL,
    average_cost NUMERIC(19,4) NOT NULL,
    current_value NUMERIC(19,4),
    total_value NUMERIC(19,4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, company_id)
);

-- Portfolio snapshots table
CREATE TABLE portfolio_snapshots (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    total_value NUMERIC(19,4) NOT NULL,
    stocks_value NUMERIC(19,4),
    cash_balance NUMERIC(19,4),
    profit_loss_percent NUMERIC(10,4),
    dividend_earned NUMERIC(19,4),
    snapshot_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trading algorithms table
CREATE TABLE trading_algorithms (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    parameters JSONB,
    win_rate NUMERIC(5,2),
    sharpe_ratio NUMERIC(10,4),
    max_drawdown NUMERIC(10,4),
    is_public BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trading signals table
CREATE TABLE trading_signals (
    id BIGSERIAL PRIMARY KEY,
    algorithm_id BIGINT NOT NULL REFERENCES trading_algorithms(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    signal_type VARCHAR(50) NOT NULL,
    strength NUMERIC(10,4),
    confidence NUMERIC(5,4),
    price_at_signal NUMERIC(19,4),
    target_price NUMERIC(19,4),
    stop_loss NUMERIC(19,4),
    timeframe VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Trade insights table
CREATE TABLE trade_insights (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT REFERENCES companies(id),
    insight_type VARCHAR(50),
    content TEXT NOT NULL,
    priority INTEGER,
    is_published BOOLEAN DEFAULT FALSE,
    published_at TIMESTAMP,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User metrics table
CREATE TABLE user_metrics (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    win_trades BIGINT DEFAULT 0,
    loss_trades BIGINT DEFAULT 0,
    daily_profit_loss NUMERIC(19,4),
    sharpe_ratio NUMERIC(10,4),
    max_drawdown NUMERIC(10,4),
    largest_win NUMERIC(19,4),
    largest_loss NUMERIC(19,4),
    metric_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User preferences table
CREATE TABLE user_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    notifications_enabled BOOLEAN DEFAULT TRUE,
    theme VARCHAR(20) DEFAULT 'LIGHT',
    risk_level VARCHAR(20) DEFAULT 'MEDIUM',
    two_factor_auth BOOLEAN DEFAULT FALSE,
    portfolio_visible BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User algorithm subscriptions table
CREATE TABLE user_algorithm_subscriptions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    algorithm_id BIGINT NOT NULL REFERENCES trading_algorithms(id),
    is_active BOOLEAN DEFAULT TRUE,
    auto_trade BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, algorithm_id)
);

-- Watchlists table
CREATE TABLE watchlists (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Watchlist items table
CREATE TABLE watchlist_items (
    id BIGSERIAL PRIMARY KEY,
    watchlist_id BIGINT NOT NULL REFERENCES watchlists(id),
    company_id BIGINT NOT NULL REFERENCES companies(id),
    notes TEXT,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Notifications table
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    title VARCHAR(255),
    message TEXT NOT NULL,
    type VARCHAR(50),
    is_read BOOLEAN DEFAULT FALSE,
    trading_signal_id BIGINT REFERENCES trading_signals(id),
    company_id BIGINT REFERENCES companies(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- News table
CREATE TABLE news (
    id BIGSERIAL PRIMARY KEY,
    company_id BIGINT REFERENCES companies(id),
    headline VARCHAR(255) NOT NULL,
    source VARCHAR(100),
    sentiment VARCHAR(50),
    impact_score NUMERIC(5,2),
    news_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_companies_symbol ON companies(symbol);
CREATE INDEX idx_companies_sector ON companies(sector);
CREATE INDEX idx_stock_prices_company_date ON stock_prices(company_id, price_date);
CREATE INDEX idx_orders_user_status ON orders(user_id, status);
CREATE INDEX idx_orders_created ON orders(created_at);
CREATE INDEX idx_trades_user_id ON trades(user_id);
CREATE INDEX idx_portfolio_user ON portfolio_holdings(user_id);
CREATE INDEX idx_portfolio_snapshots_user_date ON portfolio_snapshots(user_id, snapshot_date);
CREATE INDEX idx_signals_algo_company ON trading_signals(algorithm_id, company_id);
CREATE INDEX idx_signals_created ON trading_signals(created_at);
CREATE INDEX idx_insights_company ON trade_insights(company_id);
CREATE INDEX idx_metrics_user_date ON user_metrics(user_id, metric_date);
CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);
CREATE INDEX idx_news_company_date ON news(company_id, news_date);
