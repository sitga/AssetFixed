alter table approval_instance add column template_id bigint;

alter table approval_task add column node_id bigint;
alter table approval_task add column node_order int;

create table approval_template (
  id bigserial primary key,
  business_type varchar(100) not null,
  name varchar(200) not null,
  active boolean not null default false,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create table approval_node (
  id bigserial primary key,
  template_id bigint not null,
  node_order int not null,
  name varchar(200) not null,
  approver_type varchar(50) not null,
  role_code varchar(100),
  user_id bigint,
  auto_assign boolean not null default true,
  created_at timestamp not null,
  updated_at timestamp not null,
  created_by varchar(100),
  updated_by varchar(100)
);

create index idx_approval_template_type on approval_template(business_type, active);
create index idx_approval_node_template on approval_node(template_id, node_order);
