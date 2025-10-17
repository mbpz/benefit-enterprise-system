import CryptoJS from 'crypto-js'

/**
 * 加密工具类
 * 用于前端密码加密，确保密码在传输过程中的安全性
 */
class CryptoUtil {
  // 加密密钥 - 应该与后端保持一致 (32字节，AES-256)
  static SECRET_KEY = 'benefit-system-secret-key-2023-32'
  
  /**
   * 使用AES加密密码
   * @param {string} password 原始密码
   * @returns {string} 加密后的密码
   */
  static encryptPassword(password) {
    try {
      // 使用固定的IV确保每次加密结果一致
      // 密钥截取为32字节
      const key32 = this.SECRET_KEY.substring(0, 32)
      const key = CryptoJS.enc.Utf8.parse(key32)
      const iv = CryptoJS.enc.Utf8.parse(key32.substring(0, 16)) // 使用32字节密钥的前16位作为IV
      
      const encrypted = CryptoJS.AES.encrypt(password, key, {
        iv: iv,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7
      }).toString()
      
      console.log('密码加密成功')
      return encrypted
    } catch (error) {
      console.error('密码加密失败:', error)
      throw new Error('密码加密失败')
    }
  }
  
  /**
   * 使用AES解密密码
   * @param {string} encryptedPassword 加密的密码
   * @returns {string} 解密后的密码
   */
  static decryptPassword(encryptedPassword) {
    try {
      // 密钥截取为32字节
      const key32 = this.SECRET_KEY.substring(0, 32)
      const key = CryptoJS.enc.Utf8.parse(key32)
      const iv = CryptoJS.enc.Utf8.parse(key32.substring(0, 16)) // 使用32字节密钥的前16位作为IV
      
      const decrypted = CryptoJS.AES.decrypt(encryptedPassword, key, {
        iv: iv,
        mode: CryptoJS.mode.CBC,
        padding: CryptoJS.pad.Pkcs7
      })
      
      return decrypted.toString(CryptoJS.enc.Utf8)
    } catch (error) {
      console.error('密码解密失败:', error)
      throw new Error('密码解密失败')
    }
  }
  
  /**
   * 使用MD5哈希密码（用于简单哈希）
   * @param {string} password 原始密码
   * @returns {string} MD5哈希值
   */
  static hashPassword(password) {
    try {
      return CryptoJS.MD5(password).toString()
    } catch (error) {
      console.error('密码哈希失败:', error)
      throw new Error('密码哈希失败')
    }
  }
  
  /**
   * 使用SHA256哈希密码
   * @param {string} password 原始密码
   * @returns {string} SHA256哈希值
   */
  static sha256Hash(password) {
    try {
      return CryptoJS.SHA256(password).toString()
    } catch (error) {
      console.error('SHA256哈希失败:', error)
      throw new Error('SHA256哈希失败')
    }
  }
  
  /**
   * 生成随机盐值
   * @param {number} length 盐值长度
   * @returns {string} 随机盐值
   */
  static generateSalt(length = 16) {
    return CryptoJS.lib.WordArray.random(length).toString()
  }
  
  /**
   * 使用盐值哈希密码
   * @param {string} password 原始密码
   * @param {string} salt 盐值
   * @returns {string} 加盐哈希值
   */
  static hashWithSalt(password, salt) {
    try {
      return CryptoJS.SHA256(password + salt).toString()
    } catch (error) {
      console.error('加盐哈希失败:', error)
      throw new Error('加盐哈希失败')
    }
  }
}

export default CryptoUtil
