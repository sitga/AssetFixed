DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'org_department'
  ) THEN
    UPDATE org_department
    SET name = '总部'
    WHERE name IN ('鎬婚儴', 'Headquarters');
  END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'org_role'
  ) THEN
    UPDATE org_role
    SET name = '系统管理员'
    WHERE code = 'ADMIN'
      AND name IN ('绯荤粺绠＄悊鍛?', 'System Administrator');
  END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'org_user'
  ) THEN
    UPDATE org_user
    SET display_name = '系统管理员'
    WHERE display_name IN ('绯荤粺绠＄悊鍛?', 'Administrator');
  END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'asset_code_rule'
  ) THEN
    UPDATE asset_code_rule
    SET name = '默认资产编号规则'
    WHERE name IN ('榛樿璧勪骇缂栧彿瑙勫垯', 'Default Asset Code');
  END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'approval_template'
  ) THEN
    UPDATE approval_template
    SET name = '默认资产审批模板'
    WHERE name IN ('榛樿璧勪骇瀹℃壒妯℃澘');
  END IF;

  IF EXISTS (
    SELECT 1 FROM information_schema.tables WHERE table_name = 'approval_node'
  ) THEN
    UPDATE approval_node
    SET name = '系统管理员审批'
    WHERE name IN ('绠＄悊鍛樺鎵?');
  END IF;
END $$;
