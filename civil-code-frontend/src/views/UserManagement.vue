<template>
  <div class="user-management-page">
    <div class="page-header">
      <h1 class="page-title">用户服务管理</h1>
      <p class="page-description">完整的用户生命周期管理，如民法典中的权利行使</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="user-tabs">
        <!-- 用户管理 -->
        <el-tab-pane label="用户管理" name="users">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索用户..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedRole" placeholder="角色筛选" clearable>
                <el-option label="全部角色" value="" />
                <el-option label="管理员" value="ADMIN" />
                <el-option label="普通用户" value="USER" />
                <el-option label="学习者" value="LEARNER" />
              </el-select>
              <el-button type="primary" @click="fetchUsers">搜索</el-button>
              <el-button type="success" @click="showCreateUserDialog">新增用户</el-button>
            </div>

            <el-table :data="users" style="width: 100%" v-loading="loading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="email" label="邮箱" />
              <el-table-column prop="nickname" label="昵称" />
              <el-table-column prop="roles" label="角色">
                <template #default="scope">
                  <el-tag
                    v-for="role in scope.row.roles"
                    :key="role"
                    type="primary"
                    style="margin-right: 5px"
                  >
                    {{ role }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.isActive ? 'success' : 'danger'">
                    {{ scope.row.isActive ? '激活' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="lastLoginTime" label="最后登录" width="180" />
              <el-table-column label="操作" width="250">
                <template #default="scope">
                  <el-button size="small" @click="viewUserDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="primary" @click="editUser(scope.row)">编辑</el-button>
                  <el-button 
                    size="small" 
                    :type="scope.row.isActive ? 'warning' : 'success'"
                    @click="toggleUserStatus(scope.row)"
                  >
                    {{ scope.row.isActive ? '禁用' : '激活' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalUsers"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <!-- 角色权限管理 -->
        <el-tab-pane label="角色权限" name="roles">
          <div class="tab-content">
            <div class="toolbar">
              <el-button type="primary" @click="showCreateRoleDialog">新增角色</el-button>
            </div>

            <el-table :data="roles" style="width: 100%" v-loading="rolesLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="角色名称" />
              <el-table-column prop="code" label="角色代码" />
              <el-table-column prop="description" label="描述" />
              <el-table-column prop="permissions" label="权限">
                <template #default="scope">
                  <el-tag
                    v-for="permission in scope.row.permissions.slice(0, 3)"
                    :key="permission"
                    size="small"
                    style="margin-right: 5px"
                  >
                    {{ permission }}
                  </el-tag>
                  <span v-if="scope.row.permissions.length > 3">
                    +{{ scope.row.permissions.length - 3 }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="editRole(scope.row)">编辑</el-button>
                  <el-button size="small" type="primary" @click="managePermissions(scope.row)">权限管理</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 社区管理 -->
        <el-tab-pane label="社区管理" name="community">
          <div class="tab-content">
            <div class="community-stats">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><ChatDotRound /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ communityStats.totalPosts }}</div>
                        <div class="stat-label">总帖子数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><ChatLineRound /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ communityStats.totalReplies }}</div>
                        <div class="stat-label">总回复数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><User /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ communityStats.activeUsers }}</div>
                        <div class="stat-label">活跃用户</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><UserFilled /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ communityStats.studyGroups }}</div>
                        <div class="stat-label">学习小组</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <el-card class="community-posts">
              <template #header>
                <div class="card-header">
                  <span>社区帖子管理</span>
                  <el-button type="primary" size="small">发布公告</el-button>
                </div>
              </template>
              <el-table :data="communityPosts" style="width: 100%">
                <el-table-column prop="title" label="标题" />
                <el-table-column prop="author" label="作者" width="120" />
                <el-table-column prop="category" label="分类" width="100" />
                <el-table-column prop="replyCount" label="回复数" width="80" />
                <el-table-column prop="viewCount" label="浏览数" width="80" />
                <el-table-column prop="createdAt" label="发布时间" width="180" />
                <el-table-column label="操作" width="150">
                  <template #default="scope">
                    <el-button size="small" @click="viewPost(scope.row)">查看</el-button>
                    <el-button size="small" type="danger" @click="deletePost(scope.row)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </el-tab-pane>

        <!-- 统计分析 -->
        <el-tab-pane label="统计分析" name="statistics">
          <div class="tab-content">
            <div class="stats-overview">
              <el-row :gutter="20">
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><User /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ userStats.totalUsers }}</div>
                        <div class="stat-label">总用户数</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><UserFilled /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ userStats.activeUsers }}</div>
                        <div class="stat-label">活跃用户</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><Calendar /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ userStats.newUsersToday }}</div>
                        <div class="stat-label">今日新增</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
                <el-col :span="6">
                  <el-card class="stat-card">
                    <div class="stat-content">
                      <div class="stat-icon">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="stat-info">
                        <div class="stat-value">{{ userStats.loginRate }}%</div>
                        <div class="stat-label">登录率</div>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 用户详情对话框 -->
    <el-dialog v-model="userDetailDialogVisible" title="用户详情" width="600px">
      <div v-if="selectedUser" class="user-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户ID">{{ selectedUser.id }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ selectedUser.username }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ selectedUser.email }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ selectedUser.nickname }}</el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag v-for="role in selectedUser.roles" :key="role" style="margin-right: 5px">
              {{ role }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedUser.isActive ? 'success' : 'danger'">
              {{ selectedUser.isActive ? '激活' : '禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ selectedUser.lastLoginTime }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ selectedUser.createdAt }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <!-- 创建/编辑用户对话框 -->
    <el-dialog v-model="userFormDialogVisible" :title="isEditMode ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="userForm" :rules="userFormRules" ref="userFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" :disabled="isEditMode" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEditMode">
          <el-input v-model="userForm.password" type="password" />
        </el-form-item>
        <el-form-item label="角色" prop="roles">
          <el-select v-model="userForm.roles" multiple placeholder="请选择角色">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
            <el-option label="学习者" value="LEARNER" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="userFormDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitUserForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>