-- 通知记录管理菜单配置
-- 需要在menu表中添加以下记录

-- 父菜单：通知记录管理
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
VALUES (NULL, NOW(), 'tongzhijilu', 'list', '通知记录管理', 0);

-- 获取刚插入的父菜单ID（假设为 @parent_id）
-- 子菜单权限配置
-- 注意：请根据实际情况修改parentid的值

-- 查看权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '查看', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;

-- 新增权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '新增', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;

-- 修改权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '修改', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;

-- 删除权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '删除', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;

-- 统计权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '统计', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;

-- 重试权限
INSERT INTO `menu` (`id`, `addtime`, `menujson`, `menujump`, `menuname`, `parentid`) 
SELECT NULL, NOW(), '', '', '重试', id FROM `menu` WHERE `menuname` = '通知记录管理' AND `parentid` = 0;
