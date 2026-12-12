-- contrato
INSERT INTO
    config.contrato (
        id,
        ativo,
        datacontrato,
        dataterminocontrato,
        numeromaximosessoes,
        tipocontratoid,
        tenant
    )
SELECT
    nextval('config.contrato_id_seq' :: regclass),
    true,
    '2024-04-24',
    '2025-08-24',
    10,
    2,
    'agendafacil'
WHERE
    NOT EXISTS (
        SELECT
            1
        FROM
            config.contrato
        WHERE
            tenant = 'agendafacil'
    );

INSERT INTO
    config.tenant (id, tenant, contratoid)
SELECT
    nextval('config.tenant_id_seq' :: regclass),
    'agendafacil',
    (
        select
            id
        from
            config.contrato
        where
            tenant = 'agendafacil'
    )
WHERE
    NOT EXISTS (
        SELECT
            1
        FROM
            config.tenant
        WHERE
            tenant = 'agendafacil'
    );