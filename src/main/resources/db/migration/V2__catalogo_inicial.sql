-- Especificações de peças reais; os preços são ilustrativos.

INSERT INTO pecas (tipo, codigo, nome, marca, preco, soquete, nucleos, threads, video_integrado, consumo_watts, chipsets_bios) VALUES
('PROCESSADOR', 'ryzen-5-5600',    'Ryzen 5 5600',    'AMD',   699.90,  'AM4',     6,  12, FALSE, 76,  'B450'),
('PROCESSADOR', 'ryzen-5-5600g',   'Ryzen 5 5600G',   'AMD',   799.90,  'AM4',     6,  12, TRUE,  88,  'B450'),
('PROCESSADOR', 'ryzen-7-5700x',   'Ryzen 7 5700X',   'AMD',   1099.90, 'AM4',     8,  16, FALSE, 76,  'B450'),
('PROCESSADOR', 'ryzen-5-7600',    'Ryzen 5 7600',    'AMD',   1299.90, 'AM5',     6,  12, TRUE,  88,  NULL),
('PROCESSADOR', 'ryzen-5-9600x',   'Ryzen 5 9600X',   'AMD',   1599.90, 'AM5',     6,  12, TRUE,  88,  'B650'),
('PROCESSADOR', 'ryzen-7-7800x3d', 'Ryzen 7 7800X3D', 'AMD',   2599.90, 'AM5',     8,  16, TRUE,  162, NULL),
('PROCESSADOR', 'core-i5-12400f',  'Core i5-12400F',  'Intel', 749.90,  'LGA1700', 6,  12, FALSE, 117, NULL),
('PROCESSADOR', 'core-i5-14600k',  'Core i5-14600K',  'Intel', 1799.90, 'LGA1700', 14, 20, TRUE,  181, 'H610,B760');

INSERT INTO pecas (tipo, codigo, nome, marca, preco, soquete, chipset, tipo_memoria, slots_memoria, memoria_maxima_gb) VALUES
('PLACA_MAE', 'asus-prime-a520m-k',         'Prime A520M-K',               'ASUS',     429.90,  'AM4',     'A520', 'DDR4', 2, 64),
('PLACA_MAE', 'asus-tuf-b450m-plus-ii',     'TUF Gaming B450M-Plus II',    'ASUS',     599.90,  'AM4',     'B450', 'DDR4', 4, 128),
('PLACA_MAE', 'gigabyte-b550-aorus-elite',  'B550 Aorus Elite V2',         'Gigabyte', 949.90,  'AM4',     'B550', 'DDR4', 4, 128),
('PLACA_MAE', 'gigabyte-b650m-ds3h',        'B650M DS3H',                  'Gigabyte', 1049.90, 'AM5',     'B650', 'DDR5', 4, 192),
('PLACA_MAE', 'asus-tuf-b650-plus',         'TUF Gaming B650-Plus',        'ASUS',     1499.90, 'AM5',     'B650', 'DDR5', 4, 192),
('PLACA_MAE', 'asus-prime-h610m-k-d4',      'Prime H610M-K D4',            'ASUS',     499.90,  'LGA1700', 'H610', 'DDR4', 2, 64),
('PLACA_MAE', 'msi-pro-b760m-a-ddr4',       'PRO B760M-A WiFi DDR4',       'MSI',      999.90,  'LGA1700', 'B760', 'DDR4', 4, 128),
('PLACA_MAE', 'msi-mag-b760-tomahawk',      'MAG B760 Tomahawk WiFi',      'MSI',      1399.90, 'LGA1700', 'B760', 'DDR5', 4, 192);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, tipo_memoria, pentes, gb_por_pente, velocidade_mts) VALUES
('MEMORIA', 'fury-beast-ddr4-8gb',      'Fury Beast 8 GB DDR4',      'Kingston', 179.90,  'DDR4', 1, 8,  3200),
('MEMORIA', 'fury-beast-ddr4-16gb',     'Fury Beast 16 GB DDR4',     'Kingston', 349.90,  'DDR4', 2, 8,  3200),
('MEMORIA', 'vengeance-lpx-ddr4-32gb',  'Vengeance LPX 32 GB DDR4',  'Corsair',  649.90,  'DDR4', 2, 16, 3200),
('MEMORIA', 'fury-beast-ddr5-16gb',     'Fury Beast 16 GB DDR5',     'Kingston', 549.90,  'DDR5', 2, 8,  5200),
('MEMORIA', 'fury-beast-ddr5-32gb',     'Fury Beast 32 GB DDR5',     'Kingston', 949.90,  'DDR5', 2, 16, 6000),
('MEMORIA', 'vengeance-ddr5-64gb',      'Vengeance 64 GB DDR5',      'Corsair',  1799.90, 'DDR5', 2, 32, 6000);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, vram_gb, consumo_watts) VALUES
('PLACA_DE_VIDEO', 'rtx-2060-6gb',        'GeForce RTX 2060',       'NVIDIA', 1099.90, 6,  160),
('PLACA_DE_VIDEO', 'rtx-3050-8gb',        'GeForce RTX 3050',       'NVIDIA', 1299.90, 8,  130),
('PLACA_DE_VIDEO', 'rx-7600-8gb',         'Radeon RX 7600',         'AMD',    1699.90, 8,  165),
('PLACA_DE_VIDEO', 'rtx-4060-8gb',        'GeForce RTX 4060',       'NVIDIA', 1999.90, 8,  115),
('PLACA_DE_VIDEO', 'rx-7800-xt-16gb',     'Radeon RX 7800 XT',      'AMD',    3499.90, 16, 263),
('PLACA_DE_VIDEO', 'rtx-4070-super-12gb', 'GeForce RTX 4070 Super', 'NVIDIA', 4199.90, 12, 220),
('PLACA_DE_VIDEO', 'rtx-5070-12gb',       'GeForce RTX 5070',       'NVIDIA', 4499.90, 12, 250);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, potencia_watts, certificacao) VALUES
('FONTE', 'corsair-cv450',    'CV450',     'Corsair', 279.90, 450, '80 Plus Bronze'),
('FONTE', 'msi-mag-a550bn',   'MAG A550BN', 'MSI',    329.90, 550, '80 Plus Bronze'),
('FONTE', 'corsair-cx650',    'CX650',     'Corsair', 429.90, 650, '80 Plus Bronze'),
('FONTE', 'msi-mag-a750gl',   'MAG A750GL', 'MSI',    649.90, 750, '80 Plus Gold'),
('FONTE', 'corsair-rm850e',   'RM850e',    'Corsair', 849.90, 850, '80 Plus Gold');
