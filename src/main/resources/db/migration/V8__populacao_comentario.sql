INSERT INTO usuario (nome, email, senha)
VALUES
    ('barbielover99', 'barbielover99@dreamhouse.com', 'senha123'),
    ('maria_dreamhouse', 'maria_dreamhouse@dreamhouse.com', 'senha123'),
    ('colecionadora_2010', 'colecionadora_2010@dreamhouse.com', 'senha123')
    ON CONFLICT (email) DO NOTHING;

INSERT INTO comentario (mensagem, data_comentario, id_usuario, id_post)
VALUES
    (
        'Eu uso saco plástico transparente próprio pra colecionáveis, protege da poeira e da luz do sol. A luz solar é o que mais desbota a caixa com o tempo!',
        '2026-08-28 10:00:00',
        (SELECT id FROM usuario WHERE email = 'barbielover99@dreamhouse.com'),
        (SELECT id FROM posts WHERE topico = 'Dicas pra guardar bonecas sem estragar a caixa?' ORDER BY id LIMIT 1)
    ),
    (
        'Também guardo longe de janelas, em local seco. Já perdi uma caixa por causa de umidade, uma tristeza!',
        '2026-08-28 15:30:00',
        (SELECT id FROM usuario WHERE email = 'maria_dreamhouse@dreamhouse.com'),
        (SELECT id FROM posts WHERE topico = 'Dicas pra guardar bonecas sem estragar a caixa?' ORDER BY id LIMIT 1)
    ),
    (
        'Uso caixas de acrílico próprias pra exibição, fica lindo e protegido ao mesmo tempo!',
        '2026-08-29 09:15:00',
        (SELECT id FROM usuario WHERE email = 'colecionadora_2010@dreamhouse.com'),
        (SELECT id FROM posts WHERE topico = 'Dicas pra guardar bonecas sem estragar a caixa?' ORDER BY id LIMIT 1)
    );
