-- Armazenamento e gabinete, e os dados que eles precisam das peças que já existiam.
-- As versões V1 e V2 não mudam: quem já tem o banco criado só roda este arquivo.

ALTER TABLE pecas ADD COLUMN formato VARCHAR(255);          -- placa-mãe
ALTER TABLE pecas ADD COLUMN m2_geracao INTEGER;            -- placa-mãe: PCIe do slot M.2 mais rápido
ALTER TABLE pecas ADD COLUMN comprimento_mm INTEGER;        -- placa de vídeo
ALTER TABLE pecas ADD COLUMN conexao VARCHAR(255);          -- armazenamento: NVMe ou SATA
ALTER TABLE pecas ADD COLUMN pcie_geracao INTEGER;          -- armazenamento NVMe
ALTER TABLE pecas ADD COLUMN capacidade_gb INTEGER;         -- armazenamento
ALTER TABLE pecas ADD COLUMN leitura_mbs INTEGER;           -- armazenamento
ALTER TABLE pecas ADD COLUMN formatos_aceitos VARCHAR(255); -- gabinete, separados por vírgula
ALTER TABLE pecas ADD COLUMN video_maximo_mm INTEGER;       -- gabinete
ALTER TABLE pecas ADD COLUMN ventoinhas INTEGER;            -- gabinete: quantas já vêm nele

UPDATE pecas SET formato = 'Micro-ATX' WHERE tipo = 'PLACA_MAE';
UPDATE pecas SET formato = 'ATX'
WHERE codigo IN ('gigabyte-b550-aorus-elite', 'asus-tuf-b650-plus', 'msi-mag-b760-tomahawk');

UPDATE pecas SET m2_geracao = 4 WHERE tipo = 'PLACA_MAE';
UPDATE pecas SET m2_geracao = 3
WHERE codigo IN ('asus-prime-a520m-k', 'asus-tuf-b450m-plus-ii', 'asus-prime-h610m-k-d4');
UPDATE pecas SET m2_geracao = 5 WHERE codigo = 'asus-tuf-b650-plus';

-- Comprimento típico; varia conforme a marca que fabrica a placa
UPDATE pecas SET comprimento_mm = 230 WHERE codigo = 'rtx-2060-6gb';
UPDATE pecas SET comprimento_mm = 240 WHERE codigo IN ('rtx-3050-8gb', 'rtx-4060-8gb');
UPDATE pecas SET comprimento_mm = 250 WHERE codigo = 'rx-7600-8gb';
UPDATE pecas SET comprimento_mm = 300 WHERE codigo = 'rtx-5070-12gb';
UPDATE pecas SET comprimento_mm = 305 WHERE codigo = 'rtx-4070-super-12gb';
UPDATE pecas SET comprimento_mm = 335 WHERE codigo = 'rx-7800-xt-16gb';

ALTER TABLE pecas DROP CONSTRAINT pecas_dados_do_tipo;
ALTER TABLE pecas ADD CONSTRAINT pecas_dados_do_tipo CHECK (
    (tipo = 'PROCESSADOR' AND soquete IS NOT NULL AND nucleos IS NOT NULL AND threads IS NOT NULL
        AND video_integrado IS NOT NULL AND consumo_watts IS NOT NULL)
    OR (tipo = 'PLACA_MAE' AND soquete IS NOT NULL AND chipset IS NOT NULL AND tipo_memoria IS NOT NULL
        AND slots_memoria IS NOT NULL AND memoria_maxima_gb IS NOT NULL
        AND formato IS NOT NULL AND m2_geracao IS NOT NULL)
    OR (tipo = 'MEMORIA' AND tipo_memoria IS NOT NULL AND pentes IS NOT NULL
        AND gb_por_pente IS NOT NULL AND velocidade_mts IS NOT NULL)
    OR (tipo = 'PLACA_DE_VIDEO' AND vram_gb IS NOT NULL AND consumo_watts IS NOT NULL
        AND comprimento_mm IS NOT NULL)
    OR (tipo = 'ARMAZENAMENTO' AND conexao IS NOT NULL AND capacidade_gb IS NOT NULL
        AND leitura_mbs IS NOT NULL AND (conexao <> 'NVMe' OR pcie_geracao IS NOT NULL))
    OR (tipo = 'FONTE' AND potencia_watts IS NOT NULL AND certificacao IS NOT NULL)
    OR (tipo = 'GABINETE' AND formatos_aceitos IS NOT NULL AND video_maximo_mm IS NOT NULL
        AND ventoinhas IS NOT NULL)
);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, conexao, pcie_geracao, capacidade_gb, leitura_mbs) VALUES
('ARMAZENAMENTO', 'kingston-a400-480gb', 'A400 480 GB',      'Kingston', 199.90,  'SATA', NULL, 480,  500),
('ARMAZENAMENTO', 'kingston-nv3-1tb',    'NV3 1 TB',         'Kingston', 399.90,  'NVMe', 4,    1000, 6000),
('ARMAZENAMENTO', 'wd-blue-sn580-1tb',   'Blue SN580 1 TB',  'WD',       429.90,  'NVMe', 4,    1000, 4150),
('ARMAZENAMENTO', 'samsung-990-pro-1tb', '990 Pro 1 TB',     'Samsung',  799.90,  'NVMe', 4,    1000, 7450),
('ARMAZENAMENTO', 'crucial-t705-1tb',    'T705 1 TB',        'Crucial',  1299.90, 'NVMe', 5,    1000, 13600);

INSERT INTO pecas (tipo, codigo, nome, marca, preco, formatos_aceitos, video_maximo_mm, ventoinhas) VALUES
('GABINETE', 'cooler-master-q300l',    'MasterBox Q300L', 'Cooler Master', 299.90, 'Micro-ATX,Mini-ITX',     360, 1),
('GABINETE', 'montech-air-100-argb',   'Air 100 ARGB',    'Montech',       399.90, 'Micro-ATX,Mini-ITX',     330, 4),
('GABINETE', 'nzxt-h5-flow',           'H5 Flow',         'NZXT',          599.90, 'ATX,Micro-ATX,Mini-ITX', 365, 2),
('GABINETE', 'corsair-4000d-airflow',  '4000D Airflow',   'Corsair',       649.90, 'ATX,Micro-ATX,Mini-ITX', 360, 2),
('GABINETE', 'lian-li-lancool-216',    'Lancool 216',     'Lian Li',       799.90, 'ATX,Micro-ATX,Mini-ITX', 392, 3);
