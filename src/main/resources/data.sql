-- Изчистване (опционално, ако има стари)
-- Пълнене на Марки
INSERT IGNORE INTO car_brands (id, name) VALUES (1, 'BMW');
INSERT IGNORE INTO car_brands (id, name) VALUES (2, 'Peugeot');
INSERT IGNORE INTO car_brands (id, name) VALUES (3, 'Mazda');
INSERT IGNORE INTO car_brands (id, name) VALUES (4, 'Volkswagen');

-- Пъл IGNOREнене на Модели за BMW (brand_id = 1)
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('X5', 1);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('3 Series', 1);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('5 Series', 1);

-- Пъл IGNOREнене на Модели за Peugeot (brand_id = 2)
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('308', 2);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('508', 2);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('206', 2);

-- Пъл IGNOREнене на Модели за Mazda (brand_id = 3)
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('Mazda 6', 3);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('CX-5', 3);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('MX-5', 3);

-- Пълнене на Модели за Volkswagen (brand_id = 4)
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('Golf', 4);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('Passat', 4);
INSERT IGNORE INTO car_models (name, brand_id) VALUES ('Tiguan', 4);