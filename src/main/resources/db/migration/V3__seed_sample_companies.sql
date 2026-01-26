-- V3__seed_sample_companies.sql
-- Seed sample companies across different sectors

INSERT INTO companies (symbol, name, sector, market_cap_billion, employees, founded_year, headquarters, website_url, logo_url, ceo_name, current_price, pe_ratio, dividend_yield, weekly_high_52, weekly_low_52) VALUES
-- Technology
('AAPL', 'Apple Inc', 'TECHNOLOGY', 2850.00, 161000, 1976, 'Cupertino, CA', 'https://apple.com', 'https://logo.clearbit.com/apple.com', 'Tim Cook', 185.50, 28.5, 0.45, 199.62, 124.17),
('MSFT', 'Microsoft Corporation', 'TECHNOLOGY', 2640.00, 221000, 1975, 'Redmond, WA', 'https://microsoft.com', 'https://logo.clearbit.com/microsoft.com', 'Satya Nadella', 375.04, 35.2, 0.80, 415.50, 266.77),
('GOOG', 'Alphabet Inc', 'TECHNOLOGY', 1750.00, 190234, 1998, 'Mountain View, CA', 'https://google.com', 'https://logo.clearbit.com/google.com', 'Sundar Pichai', 138.52, 25.1, 0.00, 152.25, 95.52),
('META', 'Meta Platforms Inc', 'TECHNOLOGY', 480.00, 67317, 2004, 'Menlo Park, CA', 'https://meta.com', 'https://logo.clearbit.com/meta.com', 'Mark Zuckerberg', 315.80, 22.3, 0.00, 395.63, 145.02),
('NVDA', 'NVIDIA Corporation', 'TECHNOLOGY', 1200.00, 28000, 1993, 'Santa Clara, CA', 'https://nvidia.com', 'https://logo.clearbit.com/nvidia.com', 'Jensen Huang', 875.26, 65.8, 0.02, 999.02, 326.00),
-- Finance
('JPM', 'JPMorgan Chase', 'FINANCE', 450.00, 316000, 1968, 'New York, NY', 'https://jpmorganchase.com', 'https://logo.clearbit.com/jpmorganchase.com', 'Jamie Dimon', 168.52, 12.5, 2.85, 198.13, 134.52),
('BAC', 'Bank of America', 'FINANCE', 320.00, 216000, 1998, 'Charlotte, NC', 'https://bankofamerica.com', 'https://logo.clearbit.com/bankofamerica.com', 'Brian Moynihan', 38.65, 11.2, 2.45, 48.92, 28.15),
('WFC', 'Wells Fargo', 'FINANCE', 180.00, 245000, 1852, 'San Francisco, CA', 'https://wellsfargo.com', 'https://logo.clearbit.com/wellsfargo.com', 'Charlie Scharf', 58.43, 13.8, 2.65, 72.15, 41.20),
-- Healthcare
('JNJ', 'Johnson & Johnson', 'HEALTHCARE', 430.00, 135000, 1886, 'New Brunswick, NJ', 'https://jnj.com', 'https://logo.clearbit.com/jnj.com', 'Joaquin Duato', 158.92, 26.5, 2.60, 165.08, 125.45),
('UNH', 'UnitedHealth Group', 'HEALTHCARE', 520.00, 440000, 1977, 'Minnetonka, MN', 'https://unitedhealthgroup.com', 'https://logo.clearbit.com/unitedhealthgroup.com', 'Andrew Witty', 485.52, 24.1, 1.40, 549.80, 340.20),
('PFE', 'Pfizer Inc', 'HEALTHCARE', 180.00, 43000, 1849, 'New York, NY', 'https://pfizer.com', 'https://logo.clearbit.com/pfizer.com', 'Albert Bourla', 28.15, 18.5, 5.80, 35.20, 21.10),
-- Energy
('XOM', 'Exxon Mobil', 'ENERGY', 520.00, 73000, 1870, 'Irving, TX', 'https://exxonmobil.com', 'https://logo.clearbit.com/exxonmobil.com', 'Darren Woods', 98.75, 9.5, 3.20, 120.50, 60.30),
('CVX', 'Chevron Corporation', 'ENERGY', 280.00, 43000, 1879, 'San Ramon, CA', 'https://chevron.com', 'https://logo.clearbit.com/chevron.com', 'Mike Wirth', 157.40, 10.2, 3.85, 182.60, 96.40),
-- Consumer
('WMT', 'Walmart Inc', 'CONSUMER', 450.00, 2100000, 1962, 'Bentonville, AR', 'https://walmart.com', 'https://logo.clearbit.com/walmart.com', 'Doug McMillon', 98.35, 28.5, 1.45, 108.25, 79.50),
('COST', 'Costco Wholesale', 'CONSUMER', 320.00, 304000, 1983, 'Issaquah, WA', 'https://costco.com', 'https://logo.clearbit.com/costco.com', 'Ron Vachris', 875.50, 47.2, 0.65, 950.00, 550.25),
('MCD', 'McDonald''s Corporation', 'CONSUMER', 210.00, 200000, 1955, 'Chicago, IL', 'https://mcdonalds.com', 'https://logo.clearbit.com/mcdonalds.com', 'Chris Kempczinski', 295.30, 27.3, 2.40, 320.80, 220.15),
('SBUX', 'Starbucks Corporation', 'CONSUMER', 115.00, 383000, 1971, 'Seattle, WA', 'https://starbucks.com', 'https://logo.clearbit.com/starbucks.com', 'Laxman Narasimhan', 95.75, 32.1, 2.85, 108.50, 65.20),
-- Industrial
('BA', 'Boeing Company', 'INDUSTRIAL', 190.00, 142000, 1916, 'Chicago, IL', 'https://boeing.com', 'https://logo.clearbit.com/boeing.com', 'Kristin Robertson', 180.50, 35.2, 0.00, 258.75, 118.00),
('CAT', 'Caterpillar Inc', 'INDUSTRIAL', 180.00, 108000, 1925, 'Irving, TX', 'https://caterpillar.com', 'https://logo.clearbit.com/caterpillar.com', 'Jim Umpleby', 310.20, 19.5, 2.15, 372.50, 195.80),
-- Real Estate
('ARE', 'Alexandria Real Estate', 'REAL_ESTATE', 42.00, 1100, 1994, 'San Diego, CA', 'https://alexandria.com', 'https://logo.clearbit.com/alexandria.com', 'Peter Moglia', 160.85, 28.5, 3.20, 185.50, 110.25),
('PLD', 'Prologis Inc', 'REAL_ESTATE', 95.00, 1900, 1997, 'San Francisco, CA', 'https://prologis.com', 'https://logo.clearbit.com/prologis.com', 'Hamid Moghadam', 95.40, 24.2, 3.45, 104.50, 62.15),
-- Utilities
('DUK', 'Duke Energy', 'UTILITIES', 185.00, 130000, 1904, 'Charlotte, NC', 'https://dukeenergy.com', 'https://logo.clearbit.com/dukeenergy.com', 'Lynn Good', 102.50, 16.8, 4.15, 118.75, 82.30),
('SO', 'Southern Company', 'UTILITIES', 180.00, 155000, 1945, 'Atlanta, GA', 'https://southerncompany.com', 'https://logo.clearbit.com/southerncompany.com', 'Thomas Fanning', 77.85, 18.2, 4.65, 95.25, 58.50);
