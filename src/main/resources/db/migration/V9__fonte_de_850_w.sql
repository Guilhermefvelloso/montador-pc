-- As placas mais fortes pedem 750 W ou mais, e só havia a fonte de 1200 W. Preço ilustrativo.
INSERT INTO pecas (tipo, codigo, nome, marca, preco, potencia_watts, certificacao) VALUES
('FONTE', 'nzxt-c850-gold', 'C850 Gold', 'NZXT', 849.90, 850, '80 Plus Gold');

-- Ele virou o de 500 GB na V8 e estava mais caro que o MP400 de 1 TB.
UPDATE pecas SET preco = 299.90 WHERE codigo = 'samsung-970-evo-plus';
