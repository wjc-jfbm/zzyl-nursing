-- =============================================
-- 中州养老 - 护理业务模块数据库初始化脚本
-- 包含：护理项目、护理等级、护理计划、小智AI咨询
-- =============================================

-- ----------------------------
-- 1. 护理项目表
-- ----------------------------
drop table if exists nursing_project;
create table nursing_project (
  id                  bigint(20)      not null auto_increment    comment '编号',
  name                varchar(100)    default ''                 comment '名称',
  order_no            int(4)          default 0                  comment '排序号',
  unit                varchar(50)     default ''                 comment '单位',
  price               decimal(10,2)   default 0.00              comment '价格',
  image               varchar(500)    default ''                 comment '图片',
  nursing_requirement varchar(1000)   default ''                 comment '护理要求',
  status              char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time         datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb auto_increment=100 comment = '护理项目表';

-- ----------------------------
-- 2. 护理等级表
-- ----------------------------
drop table if exists nursing_level;
create table nursing_level (
  id                  bigint(20)      not null auto_increment    comment '序号',
  name                varchar(100)    default ''                 comment '护理等级名称',
  plan_id             bigint(20)      default null               comment '执行护理计划ID',
  fee                 decimal(10,2)   default 0.00              comment '护理费用（元/月）',
  status              char(1)         default '0'                comment '状态（0正常 1停用）',
  description         varchar(1000)   default ''                 comment '等级说明',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time         datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb auto_increment=100 comment = '护理等级表';

-- ----------------------------
-- 3. 护理计划表
-- ----------------------------
drop table if exists nursing_plan;
create table nursing_plan (
  id                  bigint(20)      not null auto_increment    comment '编号',
  sort_no             int(4)          default 0                  comment '排序号',
  plan_name           varchar(100)    default ''                 comment '名称',
  status              char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by           varchar(64)     default ''                 comment '创建者',
  create_time         datetime                                   comment '创建时间',
  update_by           varchar(64)     default ''                 comment '更新者',
  update_time         datetime                                   comment '更新时间',
  remark              varchar(500)    default null               comment '备注',
  primary key (id)
) engine=innodb auto_increment=100 comment = '护理计划表';

-- =============================================
-- 4. 菜单数据 - 护理管理 & 小智AI咨询
-- =============================================

-- 一级菜单：护理管理
insert into sys_menu values('5', '护理管理', '0', '5', 'nursing', null, '', '', 1, 0, 'M', '0', '0', '', 'education', 'admin', sysdate(), '', null, '护理管理目录');

-- 二级菜单：护理项目
insert into sys_menu values('500', '护理项目', '5', '1', 'project', 'nursing/project/index', '', '', 1, 0, 'C', '0', '0', 'nursing:project:list', 'list', 'admin', sysdate(), '', null, '护理项目菜单');

-- 护理项目按钮权限
insert into sys_menu values('5000', '护理项目查询', '500', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:project:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5001', '护理项目新增', '500', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:project:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5002', '护理项目修改', '500', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:project:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5003', '护理项目删除', '500', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:project:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5004', '护理项目导出', '500', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:project:export', '#', 'admin', sysdate(), '', null, '');

-- 二级菜单：护理等级
insert into sys_menu values('501', '护理等级', '5', '2', 'nursing_level', 'nursing_level/nursing_level/index', '', '', 1, 0, 'C', '0', '0', 'nursing_level:nursing_level:list', 'row', 'admin', sysdate(), '', null, '护理等级菜单');

-- 护理等级按钮权限
insert into sys_menu values('5010', '护理等级查询', '501', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_level:nursing_level:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5011', '护理等级新增', '501', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_level:nursing_level:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5012', '护理等级修改', '501', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_level:nursing_level:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5013', '护理等级删除', '501', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_level:nursing_level:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5014', '护理等级导出', '501', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_level:nursing_level:export', '#', 'admin', sysdate(), '', null, '');

-- 二级菜单：护理计划
insert into sys_menu values('502', '护理计划', '5', '3', 'nursing_plan', 'nursing_plan/nursing_plan/index', '', '', 1, 0, 'C', '0', '0', 'nursing_plan:nursing_plan:list', 'date-range', 'admin', sysdate(), '', null, '护理计划菜单');

-- 护理计划按钮权限
insert into sys_menu values('5020', '护理计划查询', '502', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_plan:nursing_plan:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5021', '护理计划新增', '502', '2', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_plan:nursing_plan:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5022', '护理计划修改', '502', '3', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_plan:nursing_plan:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5023', '护理计划删除', '502', '4', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_plan:nursing_plan:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values('5024', '护理计划导出', '502', '5', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing_plan:nursing_plan:export', '#', 'admin', sysdate(), '', null, '');

-- 二级菜单：小智AI咨询
insert into sys_menu values('503', '小智AI咨询', '5', '4', 'aiconsult', 'aiconsult/aiconsult', '', '', 1, 0, 'C', '0', '0', 'nursing:aiconsult:list', 'guide', 'admin', sysdate(), '', null, '小智AI护理咨询助手');

-- 小智AI咨询按钮权限
insert into sys_menu values('5030', '小智AI咨询', '503', '1', '', '', '', '', 1, 0, 'F', '0', '0', 'nursing:aiconsult:query', '#', 'admin', sysdate(), '', null, '');
