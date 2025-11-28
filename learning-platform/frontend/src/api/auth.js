import request from './request'

export default {
  /**
   * 用户登录
   * @param {string} username 用户名
   * @param {string} password 密码
   * @returns {Promise}
   */
  login(username, password) {
    return request({
      url: '/auth/login',
      method: 'post',
      data: { username, password }
    })
  },
  
  /**
   * 用户注册
   * @param {Object} userData 用户信息
   * @returns {Promise}
   */
  register(userData) {
    return request({
      url: '/auth/register',
      method: 'post',
      data: userData
    })
  },
  
  /**
   * 获取当前用户信息
   * @returns {Promise}
   */
  getUserInfo() {
    return request({
      url: '/user/me',
      method: 'get'
    })
  },
  
  /**
   * 更新用户信息
   * @param {Object} userData 用户信息
   * @returns {Promise}
   */
  updateUserInfo(userData) {
    return request({
      url: '/user/update',
      method: 'put',
      data: userData
    })
  },
  
  /**
   * 修改密码
   * @param {string} oldPassword 旧密码
   * @param {string} newPassword 新密码
   * @returns {Promise}
   */
  changePassword(oldPassword, newPassword) {
    return request({
      url: '/user/change-password',
      method: 'post',
      data: { oldPassword, newPassword }
    })
  }
} 