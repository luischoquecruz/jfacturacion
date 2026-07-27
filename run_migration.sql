DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='factura' AND column_name='tipo_documento_identidad') THEN
        ALTER TABLE factura ADD COLUMN tipo_documento_identidad INTEGER DEFAULT 1;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='factura' AND column_name='complemento') THEN
        ALTER TABLE factura ADD COLUMN complemento VARCHAR(5);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='cliente' AND column_name='tipo_documento_identidad') THEN
        ALTER TABLE cliente ADD COLUMN tipo_documento_identidad INTEGER DEFAULT 1;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='cliente' AND column_name='complemento') THEN
        ALTER TABLE cliente ADD COLUMN complemento VARCHAR(5);
    END IF;
END;
$$;
