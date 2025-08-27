<template>
  <div class="community-service-page">
    <div class="page-header">
      <h1 class="page-title">社区服务管理</h1>
      <p class="page-description">法律学习社区的互助交流平台</p>
    </div>

    <div class="page-content">
      <el-tabs v-model="activeTab" class="community-tabs">
        <el-tab-pane label="帖子管理" name="posts">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索帖子..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-select v-model="selectedCategory" placeholder="帖子分类" clearable style="margin-left: 15px; width: 150px">
                <el-option label="全部分类" value="" />
                <el-option label="法律咨询" value="咨询" />
                <el-option label="案例分享" value="案例" />
                <el-option label="学习心得" value="心得" />
                <el-option label="问题讨论" value="讨论" />
              </el-select>
              <el-select v-model="selectedType" placeholder="帖子类型" clearable style="margin-left: 15px; width: 150px">
                <el-option label="全部类型" value="" />
                <el-option label="提问" value="QUESTION" />
                <el-option label="分享" value="SHARING" />
                <el-option label="讨论" value="DISCUSSION" />
              </el-select>
              <el-button type="primary" style="margin-left: 15px" @click="fetchPosts">搜索</el-button>
              <el-button type="primary" style="margin-left: 10px" @click="createPostDialogVisible = true">发布帖子</el-button>
            </div>

            <el-table :data="postsList" style="width: 100%" v-loading="postsLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="title" label="标题" show-overflow-tooltip>
                <template #default="scope">
                  <el-link type="primary" @click="viewPostDetail(scope.row)">{{ scope.row.title }}</el-link>
                </template>
              </el-table-column>
              <el-table-column prop="postType" label="类型" width="100">
                <template #default="scope">
                  <el-tag :type="getPostTypeTag(scope.row.postType)">
                    {{ getPostTypeText(scope.row.postType) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="category" label="分类" width="100" />
              <el-table-column prop="author" label="作者" width="120" />
              <el-table-column prop="viewCount" label="浏览量" width="80" />
              <el-table-column prop="replyCount" label="回复数" width="80" />
              <el-table-column prop="likeCount" label="点赞数" width="80" />
              <el-table-column prop="createTime" label="发布时间" width="180" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button size="small" @click="viewPostDetail(scope.row)">查看</el-button>
                  <el-button size="small" type="danger" @click="deletePost(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalPosts"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <div class="tab-content">
            <div class="toolbar">
              <el-input
                v-model="userSearchKeyword"
                placeholder="搜索用户..."
                style="width: 300px"
                clearable
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-button type="primary" style="margin-left: 15px" @click="fetchUsers">搜索</el-button>
            </div>

            <el-table :data="usersList" style="width: 100%" v-loading="usersLoading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="email" label="邮箱" />
              <el-table-column prop="postCount" label="发帖数" width="100" />
              <el-table-column prop="replyCount" label="回复数" width="100" />
              <el-table-column prop="reputation" label="声望值" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
                    {{ scope.row.status === 'ACTIVE' ? '活跃' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="注册时间" width="180" />
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <el-button size="small" @click="viewUserDetail(scope.row)">查看</el-button>
                  <el-button 
                    size="small" 
                    :type="scope.row.status === 'ACTIVE' ? 'warning' : 'success'"
                    @click="toggleUserStatus(scope.row)"
                  >
                    {{ scope.row.status === 'ACTIVE' ? '禁用' : '启用' }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination-container">
              <el-pagination
                v-model:current-page="userCurrentPage"
                v-model:page-size="userPageSize"
                :page-sizes="[10, 20, 50]"
                :total="totalUsers"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleUserSizeChange"
                @current-change="handleUserCurrentChange"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="统计信息" name="statistics">
          <div class="tab-content">
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="stat-card">
                  <div class="stat-content">
                    <div class="stat-icon">
                      <el-icon><Document /></el-icon>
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
                      <el-icon><ChatDotRound /></el-icon>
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
                      <el-icon><Star /></el-icon>
                    </div>
                    <div class="stat-info">
                      <div class="stat-value">{{ communityStats.totalLikes }}</div>
                      <div class="stat-label">总点赞数</div>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <el-card class="detail-stats-card" style="margin-top: 20px">
              <template #header>
                <div class="card-header">
                  <span>社区详细统计</span>
                </div>
              </template>
              <div class="detail-stats-content">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="今日新增帖子">{{ communityStats.todayPosts }}</el-descriptions-item>
                  <el-descriptions-item label="今日新增用户">{{ communityStats.todayUsers }}</el-descriptions-item>
                  <el-descriptions-item label="热门分类">{{ communityStats.popularCategories.join(', ') }}</el-descriptions-item>
                  <el-descriptions-item label="平均回复时间">{{ communityStats.avgResponseTime }}分钟</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 发布帖子对话框 -->
    <el-dialog v-model="createPostDialogVisible" title="发布新帖子" width="600px">
      <el-form :model="newPostForm" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newPostForm.title" placeholder="请输入帖子标题" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="newPostForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="法律咨询" value="咨询" />
            <el-option label="案例分享" value="案例" />
            <el-option label="学习心得" value="心得" />
            <el-option label="问题讨论" value="讨论" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="postType">
          <el-select v-model="newPostForm.postType" placeholder="请选择类型" style="width: 100%">
            <el-option label="提问" value="QUESTION" />
            <el-option label="分享" value="SHARING" />
            <el-option label="讨论" value="DISCUSSION" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input 
            v-model="newPostForm.content" 
            type="textarea" 
            :rows="6" 
            placeholder="请输入帖子内容"
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-select 
            v-model="newPostForm.tags" 
            multiple 
            filterable 
            allow-create 
            default-first-option
            placeholder="请输入标签"
            style="width: 100%"
          >
            <el-option 
              v-for="tag in commonTags" 
              :key="tag" 
              :label="tag" 
              :value="tag"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="createPostDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 帖子详情对话框 -->
    <el-dialog v-model="postDetailDialogVisible" :title="selectedPost.title" width="800px">
      <div class="post-detail-content">
        <div class="post-header">
          <div class="post-meta">
            <span>作者: {{ selectedPost.author }}</span>
            <span>发布时间: {{ selectedPost.createTime }}</span>
            <span>分类: {{ selectedPost.category }}</span>
          </div>
          <div class="post-stats">
            <span><el-icon><View /></el-icon> {{ selectedPost.viewCount }}</span>
            <span><el-icon><ChatDotRound /></el-icon> {{ selectedPost.replyCount }}</span>
            <span><el-icon><Star /></el-icon> {{ selectedPost.likeCount }}</span>
          </div>
        </div>
        <div class="post-body" v-html="selectedPost.content"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { 
  Search, Document, ChatDotRound, User, Star, 
  View, Connection, Timer, DataAnalysis 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

// 页面状态
const activeTab = ref('posts')
const postsLoading = ref(false)
const usersLoading = ref(false)
const createPostDialogVisible = ref(false)
const postDetailDialogVisible = ref(false)

// 帖子数据
const postsList = ref([
  {
    id: 1,
    title: '关于合同法中违约责任的认定问题',
    postType: 'QUESTION',
    category: '咨询',
    author: '张三',
    viewCount: 125,
    replyCount: 8,
    likeCount: 15,
    content: '在实际案例中，如何准确判断违约责任的承担...',
    createTime: '2024-01-15 10:30:00'
  },
  {
    id: 2,
    title: '分享一个有趣的婚姻法案例',
    postType: 'SHARING',
    category: '案例',
    author: '李四',
    viewCount: 245,
    replyCount: 12,
    likeCount: 32,
    content: '最近遇到一个关于夫妻财产分割的案例...',
    createTime: '2024-01-14 15:45:00'
  }
])

const totalPosts = ref(128)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedType = ref('')

// 用户数据
const usersList = ref([
  {
    id: 1001,
    username: '张三',
    email: 'zhangsan@example.com',
    postCount: 25,
    replyCount: 120,
    reputation: 850,
    status: 'ACTIVE',
    createTime: '2023-12-01 09:00:00'
  },
  {
    id: 1002,
    username: '李四',
    email: 'lisi@example.com',
    postCount: 18,
    replyCount: 85,
    reputation: 620,
    status: 'ACTIVE',
    createTime: '2023-12-05 14:30:00'
  }
])

const totalUsers = ref(256)
const userCurrentPage = ref(1)
const userPageSize = ref(10)
const userSearchKeyword = ref('')

// 社区统计数据
const communityStats = ref({
  totalPosts: 1245,
  totalReplies: 3420,
  activeUsers: 856,
  totalLikes: 2156,
  todayPosts: 25,
  todayUsers: 8,
  popularCategories: ['咨询', '案例', '心得'],
  avgResponseTime: 35
})

// 新帖子表单
const newPostForm = ref({
  title: '',
  category: '',
  postType: 'DISCUSSION',
  content: '',
  tags: [] as string[]
})

// 常用标签
const commonTags = ref(['民法典', '合同法', '婚姻法', '侵权责任', '物权法', '劳动法'])

// 选中的帖子
const selectedPost = ref({
  id: 0,
  title: '',
  postType: '',
  category: '',
  author: '',
  viewCount: 0,
  replyCount: 0,
  likeCount: 0,
  content: '',
  createTime: ''
})

// 获取帖子列表
const fetchPosts = async () => {
  try {
    postsLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('帖子列表刷新成功')
  } catch (error) {
    ElMessage.error('获取帖子列表失败')
  } finally {
    postsLoading.value = false
  }
}

// 获取用户列表
const fetchUsers = async () => {
  try {
    usersLoading.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('用户列表刷新成功')
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    usersLoading.value = false
  }
}

// 处理分页变化
const handleSizeChange = (val: number) => {
  pageSize.value = val
  fetchPosts()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  fetchPosts()
}

const handleUserSizeChange = (val: number) => {
  userPageSize.value = val
  fetchUsers()
}

const handleUserCurrentChange = (val: number) => {
  userCurrentPage.value = val
  fetchUsers()
}

// 发布帖子
const submitPost = () => {
  if (!newPostForm.value.title || !newPostForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  
  ElMessage.success('帖子发布成功')
  createPostDialogVisible.value = false
  // 重置表单
  newPostForm.value = {
    title: '',
    category: '',
    postType: 'DISCUSSION',
    content: '',
    tags: []
  }
  fetchPosts()
}

// 查看帖子详情
const viewPostDetail = (post: any) => {
  selectedPost.value = { ...post }
  postDetailDialogVisible.value = true
}

// 删除帖子
const deletePost = (post: any) => {
  ElMessageBox.confirm(`确定要删除帖子"${post.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('帖子删除成功')
    fetchPosts()
  }).catch(() => {
    // 取消删除
  })
}

// 查看用户详情
const viewUserDetail = (user: any) => {
  ElMessage.info(`查看用户${user.username}的详细信息`)
}

// 切换用户状态
const toggleUserStatus = (user: any) => {
  const action = user.status === 'ACTIVE' ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}用户"${user.username}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    user.status = user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
    ElMessage.success(`用户${action}成功`)
  }).catch(() => {
    // 取消操作
  })
}

// 获取帖子类型文本
const getPostTypeText = (type: string) => {
  const typeMap: Record<string, string> = {
    'QUESTION': '提问',
    'SHARING': '分享',
    'DISCUSSION': '讨论'
  }
  return typeMap[type] || type
}

// 获取帖子类型标签样式
const getPostTypeTag = (type: string): 'primary' | 'success' | 'warning' | 'info' | 'danger' => {
  const tagMap: Record<string, 'primary' | 'success' | 'warning' | 'info' | 'danger'> = {
    'QUESTION': 'primary',
    'SHARING': 'success',
    'DISCUSSION': 'warning'
  }
  return tagMap[type] || 'info'
}

onMounted(() => {
  fetchPosts()
  fetchUsers()
})
</script>

<style scoped lang="scss">
.community-service-page {
  .page-header {
    margin-bottom: 20px;
    
    .page-title {
      font-size: 24px;
      font-weight: 600;
      color: #1e3a8a;
      margin-bottom: 8px;
    }
    
    .page-description {
      color: #64748b;
      font-size: 14px;
    }
  }
  
  .toolbar {
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .stat-card {
    .stat-content {
      display: flex;
      align-items: center;
      padding: 20px;
      
      .stat-icon {
        font-size: 28px;
        color: #1e3a8a;
        margin-right: 15px;
      }
      
      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: #1e3a8a;
        }
        
        .stat-label {
          font-size: 14px;
          color: #64748b;
          margin-top: 4px;
        }
      }
    }
  }
  
  .detail-stats-card {
    .card-header {
      font-weight: 600;
      color: #1e3a8a;
    }
  }
  
  .post-detail-content {
    .post-header {
      border-bottom: 1px solid #e5e7eb;
      padding-bottom: 15px;
      margin-bottom: 20px;
      
      .post-meta {
        display: flex;
        gap: 20px;
        margin-bottom: 10px;
        color: #64748b;
      }
      
      .post-stats {
        display: flex;
        gap: 20px;
        
        span {
          display: flex;
          align-items: center;
          gap: 5px;
        }
      }
    }
    
    .post-body {
      line-height: 1.8;
    }
  }
}
</style>