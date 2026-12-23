/**
 * 管理员绕过模式配置
 *
 * 当后端登录接口不可用时，开启此模式可让管理员直接登录，
 * 使用预先设置的用户信息，跳过真实的用户信息获取流程。
 *
 * 注意：此模式仅用于开发调试，生产环境请关闭。
 */

/** 是否启用管理员绕过模式 */
export const ADMIN_BYPASS_ENABLED = true;

/** 管理员绕过模式使用的用户ID（对应数据库 sys_user 表中 admin 用户的 user_id） */
export const ADMIN_BYPASS_USER_ID = 'aaaa';

/** 管理员绕过模式使用的用户信息 */
export const ADMIN_BYPASS_USER = {
  userId: ADMIN_BYPASS_USER_ID,
  roles: ['admin'] as string[],
  permissions: ['*:*:*'] as string[],
  nickname: '管理员',
  userName: 'admin'
};