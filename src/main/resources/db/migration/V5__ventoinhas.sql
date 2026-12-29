-- Ventoinhas de gabinete. Preços ilustrativos.

ALTER TABLE pecas ADD COLUMN tamanho_mm INTEGER; -- ventoinha
ALTER TABLE pecas ADD COLUMN rgb BOOLEAN;        -- ventoinha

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
    OR (tipo = 'VENTOINHA' AND ventoinhas IS NOT NULL AND tamanho_mm IS NOT NULL AND rgb IS NOT NULL)
);

-- ventoinhas: no gabinete, quantas já vêm nele; aqui, quantas vêm no pacote
INSERT INTO pecas (tipo, codigo, nome, marca, preco, ventoinhas, tamanho_mm, rgb) VALUES
('VENTOINHA', 'corsair-ll120-rgb', 'LL120 RGB', 'Corsair', 699.90, 3, 120, TRUE),
('VENTOINHA', 'corsair-ql120-rgb', 'QL120 RGB', 'Corsair', 799.90, 3, 120, TRUE),
('VENTOINHA', 'corsair-sp120-rgb-elite', 'SP120 RGB Elite', 'Corsair', 449.90, 3, 120, TRUE),
('VENTOINHA', 'arctic-p12-pro-argb', 'P12 Pro A-RGB', 'Arctic', 299.90, 3, 120, TRUE),
('VENTOINHA', 'endorfy-fluctus-120-argb', 'Fluctus 120 ARGB', 'Endorfy', 119.90, 1, 120, TRUE),
('VENTOINHA', 'noctua-nf-p12', 'NF-P12', 'Noctua', 129.90, 1, 120, FALSE);
