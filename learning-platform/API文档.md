# 学习平台API文档

## 基础信息
- 基础路径：`/api`
- 认证方式：JWT Token Authentication
- 响应格式：JSON
- 请求头：
  - `Content-Type: application/json`
  - `Authorization: Bearer <token>` (需要授权的接口)

## 认证模块

### 用户登录
- **URL**: `/auth/login`
- **方法**: `POST`
- **描述**: 用户登录接口，成功后返回JWT令牌
- **请求参数**:
  ```json
  {
    "username": "string",
    "password": "string"
  }
  ```
- **响应示例**:
  ```json
  {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "username": "user1",
      "email": "user1@example.com",
      "role": "STUDENT",
      "avatar": "avatar_url",
      "status": 1
    }
  }
  ```
- **错误响应**:
  ```json
  {
    "success": false,
    "message": "用户名或密码错误"
  }
  ```

### 用户注册
- **URL**: `/auth/register`
- **方法**: `POST`
- **描述**: 用户注册接口
- **请求参数**:
  ```json
  {
    "username": "string",
    "password": "string",
    "email": "string",
    "phone": "string", // 可选
    "role": "STUDENT" // 默认为STUDENT
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "用户注册成功"
  }
  ```
- **错误响应**:
  ```json
  {
    "success": false,
    "message": "用户名已存在"
  }
  ```

## 用户模块

### 获取用户信息
- **URL**: `/users/{id}`
- **方法**: `GET`
- **描述**: 获取指定用户的详细信息
- **授权**: 需要登录
- **路径参数**:
  - `id`: 用户ID
- **响应示例**:
  ```json
  {
    "id": 1,
    "username": "user1",
    "email": "user1@example.com",
    "phone": "13800138000",
    "avatar": "avatar_url",
    "role": "STUDENT",
    "createTime": "2023-01-01T00:00:00Z",
    "updateTime": "2023-01-01T00:00:00Z",
    "status": 1
  }
  ```

### 更新用户信息
- **URL**: `/users/{id}`
- **方法**: `PUT`
- **描述**: 更新用户信息
- **授权**: 需要登录，且只能修改自己的信息或管理员权限
- **路径参数**:
  - `id`: 用户ID
- **请求参数**:
  ```json
  {
    "email": "string",
    "phone": "string",
    "avatar": "string"
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "用户信息更新成功"
  }
  ```

### 修改密码
- **URL**: `/users/{id}/password`
- **方法**: `PUT`
- **描述**: 修改用户密码
- **授权**: 需要登录，且只能修改自己的密码或管理员权限
- **路径参数**:
  - `id`: 用户ID
- **请求参数**:
  ```json
  {
    "oldPassword": "string",
    "newPassword": "string"
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "密码修改成功"
  }
  ```
- **错误响应**:
  ```json
  {
    "success": false,
    "message": "旧密码不正确"
  }
  ```

## 课程模块

### 获取课程列表
- **URL**: `/courses`
- **方法**: `GET`
- **描述**: 获取课程列表，支持分页和筛选
- **查询参数**:
  - `page`: 页码，默认为1
  - `size`: 每页大小，默认为10
  - `categoryId`: 分类ID，可选
  - `keyword`: 搜索关键词，可选
- **响应示例**:
  ```json
  {
    "total": 100,
    "pages": 10,
    "content": [
      {
        "id": 1,
        "title": "Java编程入门",
        "description": "课程描述...",
        "coverImage": "cover_url",
        "categoryId": 1,
        "categoryName": "编程开发",
        "teacherId": 10,
        "teacherName": "张老师",
        "price": 199.00,
        "studentsCount": 1000,
        "rating": 4.8,
        "createTime": "2023-01-01T00:00:00Z",
        "status": 1
      },
      // 更多课程...
    ]
  }
  ```

### 获取课程详情
- **URL**: `/courses/{id}`
- **方法**: `GET`
- **描述**: 获取指定课程的详细信息
- **路径参数**:
  - `id`: 课程ID
- **响应示例**:
  ```json
  {
    "id": 1,
    "title": "Java编程入门",
    "description": "详细的课程描述...",
    "coverImage": "cover_url",
    "categoryId": 1,
    "categoryName": "编程开发",
    "teacherId": 10,
    "teacherName": "张老师",
    "price": 199.00,
    "studentsCount": 1000,
    "rating": 4.8,
    "createTime": "2023-01-01T00:00:00Z",
    "updateTime": "2023-01-10T00:00:00Z",
    "status": 1,
    "chapters": [
      {
        "id": 1,
        "title": "第一章：Java基础",
        "description": "本章介绍Java基础语法",
        "order": 1
      }
      // 更多章节...
    ]
  }
  ```

### 创建课程
- **URL**: `/courses`
- **方法**: `POST`
- **描述**: 创建新课程
- **授权**: 需要教师或管理员权限
- **请求参数**:
  ```json
  {
    "title": "string",
    "description": "string",
    "coverImage": "string",
    "categoryId": 1,
    "price": 199.00
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "课程创建成功",
    "courseId": 1
  }
  ```

### 更新课程
- **URL**: `/courses/{id}`
- **方法**: `PUT`
- **描述**: 更新课程信息
- **授权**: 需要课程创建者或管理员权限
- **路径参数**:
  - `id`: 课程ID
- **请求参数**:
  ```json
  {
    "title": "string",
    "description": "string",
    "coverImage": "string",
    "categoryId": 1,
    "price": 199.00,
    "status": 1
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "课程更新成功"
  }
  ```

### 获取课程章节
- **URL**: `/courses/{id}/chapters`
- **方法**: `GET`
- **描述**: 获取课程的所有章节
- **路径参数**:
  - `id`: 课程ID
- **响应示例**:
  ```json
  [
    {
      "id": 1,
      "title": "第一章：Java基础",
      "description": "本章介绍Java基础语法",
      "order": 1,
      "sections": [
        {
          "id": 1,
          "title": "1.1 Java环境搭建",
          "type": "VIDEO",
          "content": "视频URL",
          "duration": 1800,
          "order": 1
        }
        // 更多小节...
      ]
    }
    // 更多章节...
  ]
  ```

## 学习进度模块

### 获取学习进度
- **URL**: `/progress/{userId}`
- **方法**: `GET`
- **描述**: 获取指定用户的学习进度
- **授权**: 需要登录，且只能查看自己的进度或教师/管理员权限
- **路径参数**:
  - `userId`: 用户ID
- **查询参数**:
  - `courseId`: 课程ID，可选
- **响应示例**:
  ```json
  [
    {
      "id": 1,
      "userId": 1,
      "courseId": 1,
      "sectionId": 3,
      "progress": 75,
      "lastStudyTime": "2023-02-01T10:30:00Z",
      "isCompleted": false
    }
    // 更多进度记录...
  ]
  ```

### 更新学习进度
- **URL**: `/progress`
- **方法**: `POST`
- **描述**: 更新用户学习进度
- **授权**: 需要登录
- **请求参数**:
  ```json
  {
    "userId": 1,
    "courseId": 1,
    "sectionId": 3,
    "progress": 85,
    "isCompleted": false
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "学习进度更新成功"
  }
  ```

## 作业模块

### 获取作业列表
- **URL**: `/assignments`
- **方法**: `GET`
- **描述**: 获取作业列表
- **查询参数**:
  - `courseId`: 课程ID，可选
  - `userId`: 用户ID，可选（教师用于查看所有学生的作业）
- **响应示例**:
  ```json
  [
    {
      "id": 1,
      "title": "Java基础练习",
      "description": "完成以下练习题...",
      "courseId": 1,
      "sectionId": 5,
      "deadline": "2023-03-01T23:59:59Z",
      "createTime": "2023-02-15T10:00:00Z"
    }
    // 更多作业...
  ]
  ```

### 提交作业
- **URL**: `/assignments/{id}/submit`
- **方法**: `POST`
- **描述**: 提交作业
- **授权**: 需要登录
- **路径参数**:
  - `id`: 作业ID
- **请求参数**:
  ```json
  {
    "content": "string", // 作业内容
    "attachments": ["url1", "url2"] // 附件URL列表，可选
  }
  ```
- **响应示例**:
  ```json
  {
    "success": true,
    "message": "作业提交成功",
    "submissionId": 1
  }
  ```

## 帖子模块


### 获取帖子列表
- **URL**: `/posts`
- **方法**: `GET`
- **描述**: 获取帖子列表，支持分页和筛选
{{ ... }
    "content": "string",
    "status": 1 // 0-草稿, 1-已发布, 2-已删除
  }
  ```
- **响应示例**:
  ```
  {
    "success": true,
    "message": "帖子更新成功"
  }
  ```

## 消息模块

### 发送站内消息
- **URL**: `/messages`
- **方法**: `POST`
- **描述**: 学生与教师之间发送站内私信，可按课程维度关联
- **授权**: 需要登录（学生/教师/管理员）
- **请求参数**:
  ```json
  {
    "receiverId": 2,
    "courseId": 1,
    "content": "要发送的消息内容"
  }
  ```

### 获取会话列表
- **URL**: `/messages/conversations`
- **方法**: `GET`
- **描述**: 按「对方用户 + 课程」维度聚合当前用户的会话列表，返回最近一条消息和未读数
- **授权**: 需要登录
- **查询参数**:
  - `courseId`：课程ID，可选
  - `size`：拉取的历史消息条数，默认 200
- **响应示例**:
  ```json
  [
    {
      "otherUserId": 2,
      "otherUserName": "student99",
      "otherUserAvatar": "avatar_url",
      "courseId": 1,
      "courseName": "测试课程",
      "lastContent": "最近一条消息内容",
      "lastTime": "2025-11-28T15:48:15+08:00",
      "unreadCount": 3
    }
  ]
  ```

### 获取会话详情
- **URL**: `/messages/conversation`
- **方法**: `GET`
- **描述**: 获取当前用户与指定对方用户在某课程下的详细消息记录，并将其中对当前用户的未读消息标记为已读
- **授权**: 需要登录
- **查询参数**:
  - `otherUserId`：对方用户ID（必填）
  - `courseId`：课程ID，可选
  - `page`：页码，可选
  - `size`：每页大小，可选
- **响应示例**:
  ```json
  [
    {
      "id": 1,
      "content": "消息内容",
      "createTime": "2025-11-28T15:48:15+08:00",
      "senderId": 1,
      "receiverId": 2,
      "isRead": 1,
      "senderName": "teacher99",
      "senderAvatar": "avatar_url"
    }
  ]
  ```

## 错误码说明

| 状态码 | 错误码 | 描述 |
| ---- | ----- | ---- |
| 400 | INVALID_REQUEST | 无效的请求参数 |
| 401 | UNAUTHORIZED | 未授权访问 |
| 403 | FORBIDDEN | 权限不足 |
| 404 | NOT_FOUND | 资源不存在 |
| 409 | CONFLICT | 资源冲突 |
| 500 | INTERNAL_ERROR | 服务器内部错误 | 