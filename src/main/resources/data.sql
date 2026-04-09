-- Initial Locations
INSERT INTO locations (id, name, address) VALUES (gen_random_uuid(), 'Downtown Office', '123 Main St, City');
INSERT INTO locations (id, name, address) VALUES (gen_random_uuid(), 'Airport Station', '456 Terminal Dr, City');

-- Initial Car Types
INSERT INTO car_types (id, category, price_per_day) VALUES (gen_random_uuid(), 'SEDAN', 55.00);
INSERT INTO car_types (id, category, price_per_day) VALUES (gen_random_uuid(), 'SUV', 85.00);
INSERT INTO car_types (id, category, price_per_day) VALUES (gen_random_uuid(), 'VAN', 110.00);

-- Available Cars (Sedan)
INSERT INTO cars (id, brand, model, production_year, license_plate, car_type_id, status, current_location_id)
VALUES (gen_random_uuid(), 'Toyota', 'Camry', 2023, 'ABC-1234', (SELECT id FROM car_types WHERE category = 'SEDAN' LIMIT 1), 'AVAILABLE', (SELECT id FROM locations WHERE name = 'Downtown Office' LIMIT 1));

-- Available Cars (SUV)
INSERT INTO cars (id, brand, model, production_year, license_plate, car_type_id, status, current_location_id)
VALUES (gen_random_uuid(), 'Honda', 'CR-V', 2024, 'XYZ-9876', (SELECT id FROM car_types WHERE category = 'SUV' LIMIT 1), 'AVAILABLE', (SELECT id FROM locations WHERE name = 'Airport Station' LIMIT 1));

-- Available Cars (Van)
INSERT INTO cars (id, brand, model, production_year, license_plate, car_type_id, status, current_location_id)
VALUES (gen_random_uuid(), 'Ford', 'Transit', 2022, 'VAN-0001', (SELECT id FROM car_types WHERE category = 'VAN' LIMIT 1), 'AVAILABLE', (SELECT id FROM locations WHERE name = 'Downtown Office' LIMIT 1));

-- Rented Car (SUV)
INSERT INTO cars (id, brand, model, production_year, license_plate, car_type_id, status, current_location_id)
VALUES (gen_random_uuid(), 'BMW', 'X5', 2024, 'RENT-9999', (SELECT id FROM car_types WHERE category = 'SUV' LIMIT 1), 'RENTED', (SELECT id FROM locations WHERE name = 'Airport Station' LIMIT 1));

