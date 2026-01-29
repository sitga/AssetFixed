create table org_department (
  id bigserial primary key,
  name varchar(200) not null,
  code varchar(100) not null unique,
  parent_id bigint,
  path varchar(500) not null,
  active boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table org_user (
  id bigserial primary key,
  username varchar(100) not null unique,
  display_name varchar(200) not null,
  password_hash varchar(200) not null,
  department_id bigint,
  email varchar(200),
  phone varchar(50),
  active boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table org_role (
  id bigserial primary key,
  code varchar(100) not null unique,
  name varchar(200) not null,
  type varchar(50) not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table org_user_role (
  id bigserial primary key,
  user_id bigint,
  role_id bigint,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table org_role_permission (
  id bigserial primary key,
  role_id bigint,
  permission_code varchar(200) not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table asset_main (
  id bigserial primary key,
  type varchar(50) not null,
  asset_code varchar(100) not null unique,
  name varchar(200) not null,
  category varchar(200),
  brand varchar(200),
  model varchar(200),
  location varchar(200),
  department_id bigint,
  assigned_user_id bigint,
  status varchar(50) not null,
  purchase_date date,
  start_use_date date,
  original_value numeric(18,2),
  net_value numeric(18,2),
  depreciation_method varchar(100),
  useful_life_months int,
  residual_rate numeric(6,4),
  remark varchar(1024),
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table asset_computer_detail (
  id bigserial primary key,
  asset_id bigint not null,
  cpu varchar(200),
  memory varchar(200),
  storage varchar(200),
  graphics varchar(200),
  os varchar(200),
  ip_address varchar(100),
  mac_address varchar(100),
  serial_number varchar(200),
  warranty_end_date date,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table asset_physical_detail (
  id bigserial primary key,
  asset_id bigint not null,
  material varchar(200),
  size varchar(200),
  color varchar(100),
  weight varchar(100),
  manufacturer varchar(200),
  serial_number varchar(200),
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table asset_code_rule (
  id bigserial primary key,
  name varchar(200) not null,
  pattern varchar(200) not null,
  prefix varchar(100),
  sequence_length int not null default 4,
  reset_cycle varchar(50) not null,
  active boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table asset_code_sequence (
  id bigserial primary key,
  rule_id bigint not null,
  period_key varchar(50) not null,
  current_value bigint not null default 0,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

alter table asset_code_sequence add constraint uk_asset_code_sequence unique (rule_id, period_key);

create table asset_event (
  id bigserial primary key,
  asset_id bigint not null,
  event_type varchar(50) not null,
  from_department_id bigint,
  to_department_id bigint,
  from_user_id bigint,
  to_user_id bigint,
  note varchar(1024),
  approval_instance_id varchar(200),
  event_time timestamp not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table approval_instance (
  id bigserial primary key,
  business_type varchar(100) not null,
  business_id bigint not null,
  title varchar(200) not null,
  requester_id bigint,
  status varchar(50) not null,
  external_instance_id varchar(200),
  payload varchar(4000),
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table approval_task (
  id bigserial primary key,
  approval_instance_id bigint not null,
  approver_id bigint,
  status varchar(50) not null,
  comment varchar(1024),
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table depreciation_policy (
  id bigserial primary key,
  name varchar(200) not null,
  method varchar(50) not null,
  useful_life_months int not null,
  residual_rate numeric(6,4) not null,
  active boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table depreciation_record (
  id bigserial primary key,
  asset_id bigint not null,
  period_date date not null,
  amount numeric(18,2) not null,
  accumulated numeric(18,2) not null,
  net_value numeric(18,2) not null,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table attachment (
  id bigserial primary key,
  asset_id bigint,
  filename varchar(500) not null,
  content_type varchar(200) not null,
  size bigint,
  storage_path varchar(500) not null,
  uploader_id bigint,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table audit_log (
  id bigserial primary key,
  user_id bigint,
  username varchar(100),
  action varchar(200) not null,
  resource_type varchar(100),
  resource_id bigint,
  detail varchar(2000),
  ip varchar(100),
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create index idx_asset_main_department on asset_main(department_id);
create index idx_asset_main_status on asset_main(status);
create index idx_asset_event_asset on asset_event(asset_id);
create index idx_approval_instance_business on approval_instance(business_type, business_id);
create index idx_attachment_asset on attachment(asset_id);
create index idx_audit_action on audit_log(action);
create index idx_asset_code_seq_rule on asset_code_sequence(rule_id, period_key);
