-- O catálogo passa a ter as peças que têm foto real de uso liberado.
-- Ficam sem foto só quatro peças, para cobrir AM5, Micro-ATX e DDR4 na Intel.
-- Os preços continuam ilustrativos.

DELETE FROM pecas WHERE codigo NOT IN (
    'ryzen-5-5600g', 'ryzen-7-5700x', 'ryzen-5-7600', 'ryzen-5-9600x', 'ryzen-7-7800x3d',
    'core-i5-12400f', 'core-i5-14600k',
    'gigabyte-b650m-ds3h', 'asus-tuf-b650-plus', 'asus-prime-h610m-k-d4', 'cooler-master-q300l');

UPDATE pecas SET chipsets_bios = 'B450,X570' WHERE tipo = 'PROCESSADOR' AND soquete = 'AM4';
UPDATE pecas SET chipsets_bios = 'H610,B760,Z690' WHERE codigo = 'core-i5-14600k';

INSERT INTO pecas (tipo, codigo, nome, marca, preco, soquete, chipset, tipo_memoria, slots_memoria, memoria_maxima_gb, formato, m2_geracao) VALUES
('PLACA_MAE', 'asus-tuf-b450-plus',      'TUF B450-Plus Gaming',         'ASUS',     649.90,  'AM4',     'B450', 'DDR4', 4, 128, 'ATX', 3),
('PLACA_MAE', 'gigabyte-b550-ud-ac',     'B550 UD AC',                   'Gigabyte', 749.90,  'AM4',     'B550', 'DDR4', 4, 128, 'ATX', 4),
('PLACA_MAE', 'asus-rog-strix-b450-f',   'ROG Strix B450-F Gaming',      'ASUS',     799.90,  'AM4',     'B450', 'DDR4', 4, 128, 'ATX', 3),
('PLACA_MAE', 'asus-prime-x570-p',       'Prime X570-P',                 'ASUS',     1099.90, 'AM4',     'X570', 'DDR4', 4, 128, 'ATX', 4),
('PLACA_MAE', 'msi-mag-b550-tomahawk',   'MAG B550 Tomahawk',            'MSI',      1149.90, 'AM4',     'B550', 'DDR4', 4, 128, 'ATX', 4),
('PLACA_MAE', 'asus-rog-strix-z690-a',   'ROG Strix Z690-A Gaming WiFi', 'ASUS',     2299.90, 'LGA1700', 'Z690', 'DDR5', 4, 128, 'ATX', 4);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, tipo_memoria, pentes, gb_por_pente, velocidade_mts) VALUES
('MEMORIA', 'crucial-ballistix-ddr4-8gb',  'Ballistix Sport 8 GB DDR4', 'Crucial',  169.90, 'DDR4', 1, 8,  2400),
('MEMORIA', 'hyperx-fury-rgb-ddr4-32gb',   'HyperX Fury RGB 32 GB DDR4', 'Kingston', 649.90, 'DDR4', 2, 16, 3200),
('MEMORIA', 'crucial-ddr5-16gb',           'DDR5 16 GB',                'Crucial',  399.90, 'DDR5', 1, 16, 4800),
('MEMORIA', 'sk-hynix-ddr5-16gb',          'DDR5 16 GB',                'SK hynix', 429.90, 'DDR5', 1, 16, 5600),
('MEMORIA', 'vengeance-rgb-ddr5-32gb',     'Vengeance RGB 32 GB DDR5',  'Corsair',  999.90, 'DDR5', 2, 16, 6000);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, vram_gb, consumo_watts, comprimento_mm) VALUES
('PLACA_DE_VIDEO', 'msi-rtx-3050-ventus',      'RTX 3050 Ventus 2X',     'MSI',      1199.90, 6,  70,  189),
('PLACA_DE_VIDEO', 'gigabyte-rtx-2060',        'RTX 2060 OC',            'Gigabyte', 1099.90, 6,  160, 226),
('PLACA_DE_VIDEO', 'zotac-rtx-3060',           'RTX 3060',               'Zotac',    1599.90, 12, 170, 232),
('PLACA_DE_VIDEO', 'asus-rx-6600-xt',          'Dual RX 6600 XT',        'ASUS',     1499.90, 8,  160, 243),
('PLACA_DE_VIDEO', 'msi-rtx-3070-ventus',      'RTX 3070 Ventus 3X OC',  'MSI',      2299.90, 8,  220, 305),
('PLACA_DE_VIDEO', 'pny-rtx-5060-ti',          'RTX 5060 Ti Dual Fan',   'PNY',      3199.90, 16, 180, 245),
('PLACA_DE_VIDEO', 'gigabyte-rtx-4070-aero',   'RTX 4070 Aero OC',       'Gigabyte', 3999.90, 12, 200, 300),
('PLACA_DE_VIDEO', 'sapphire-rx-9070-xt',      'Pulse RX 9070 XT',       'Sapphire', 4799.90, 16, 304, 320),
('PLACA_DE_VIDEO', 'sapphire-rx-7900-xtx',     'RX 7900 XTX',            'Sapphire', 6499.90, 24, 355, 287);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, conexao, pcie_geracao, capacidade_gb, leitura_mbs) VALUES
('ARMAZENAMENTO', 'kingston-a400-120gb',     'A400 120 GB',       'Kingston', 99.90,   'SATA', NULL, 120,  500),
('ARMAZENAMENTO', 'corsair-mp400-1tb',       'MP400 1 TB',        'Corsair',  449.90,  'NVMe', 3,    1000, 3480),
('ARMAZENAMENTO', 'samsung-970-evo-plus',    '970 EVO Plus 1 TB', 'Samsung',  499.90,  'NVMe', 3,    1000, 3500),
('ARMAZENAMENTO', 'samsung-980-pro-1tb',     '980 PRO 1 TB',      'Samsung',  649.90,  'NVMe', 4,    1000, 7000),
('ARMAZENAMENTO', 'crucial-p3-plus-2tb',     'P3 Plus 2 TB',      'Crucial',  899.90,  'NVMe', 4,    2000, 5000),
('ARMAZENAMENTO', 'samsung-990-pro-4tb',     '990 PRO 4 TB',      'Samsung',  2299.90, 'NVMe', 4,    4000, 7450),
('ARMAZENAMENTO', 'wd-black-sn850x-8tb',     'Black SN850X 8 TB', 'WD',       5499.90, 'NVMe', 4,    8000, 7200);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, potencia_watts, certificacao) VALUES
('FONTE', 'corsair-vs650',               'VS650',                    'Corsair',       349.90,  650,  '80 Plus White'),
('FONTE', 'corsair-cx600m',              'CX600M',                   'Corsair',       399.90,  600,  '80 Plus Bronze'),
('FONTE', 'cooler-master-mpe-gold-650',  'MPE Gold 650',             'Cooler Master', 479.90,  650,  '80 Plus Gold'),
('FONTE', 'be-quiet-straight-power-12',  'Straight Power 12 1200W',  'be quiet!',     1899.90, 1200, '80 Plus Platinum');

INSERT INTO pecas (tipo, codigo, nome, marca, preco, formatos_aceitos, video_maximo_mm, ventoinhas) VALUES
('GABINETE', 'fractal-focus-g',          'Focus G',            'Fractal Design', 399.90,  'ATX,Micro-ATX,Mini-ITX', 380, 2),
('GABINETE', 'kolink-observatory-rgb',   'Observatory RGB',    'Kolink',         449.90,  'ATX,Micro-ATX,Mini-ITX', 380, 4),
('GABINETE', 'lian-li-o11-dynamic',      'PC-O11 Dynamic',     'Lian Li',        999.90,  'ATX,Micro-ATX,Mini-ITX', 420, 0),
('GABINETE', 'corsair-780t',             'Graphite 780T',      'Corsair',        1199.90, 'ATX,Micro-ATX,Mini-ITX', 355, 3),
('GABINETE', 'lian-li-o11-dynamic-xl',   'O11 Dynamic XL',     'Lian Li',        1499.90, 'ATX,Micro-ATX,Mini-ITX', 446, 0);
