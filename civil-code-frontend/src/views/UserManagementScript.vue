<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { 
  Search, 
  ChatDotRound, 
  ChatLineRound, 
  User, 
  UserFilled, 
  Calendar, 
  TrendCharts 
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'

// 页面状态
const activeTab = ref('users')
const loading = ref(false)
const rolesLoading = ref(false)
const userDetailDialogVisible = ref(false)
const userFormDialogVisible = ref(false)
const isEditMode = ref(false)

// 用户数据
const users = ref([])
const selectedUser = ref(null)
const searchKeyword = ref('')
const selectedRole = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const totalUsers = ref(0)

// 角色数据
const roles = ref([
  {
    id: 1,
    name: '管理员',
    code: 'ADMIN',
    description: '系统管理员，拥有所有权限',
    permissions: ['SYSTEM:USER:VIEW', 'SYSTEM:USER:CREATE', 'SYSTEM:USER:UPDATE', 'SYSTEM:USER:DELETE']
  },
  {
    id: 2,
    name: '普通用户',
    code: 'USER',
    description: '普通用户，基础权限',
    permissions: ['PROFILE:VIEW', 'PROFILE:UPDATE', 'LEARNING:ACCESS']
  },
  {
    id: 3,
    name: '学习者',
    code: 'LEARNER',
    description: '学习者，学习相关权限',
    permissions: ['LEARNING:ACCESS', 'SCENARIO:ACCESS', 'CASE:VIEW']
  }
])

// 社区数据
const communityStats = ref({
  totalPosts: 156,
  totalReplies: 423,
  activeUsers: 89,
  studyGroups: 12
})

const communityPosts = ref([
  {
    id: 1,
    title: '民法典学习心得分享',
    author: '张三',
    category: '学习交流',
    replyCount: 15,
    viewCount: 234,
    createdAt: '2024-01-20 10:30:00'
  },
  {
    id: 2,
    title: '房屋租赁合同纠纷案例讨论',
    author: '李四',
    category: '案例讨论',
    replyCount: 8,
    viewCount: 156,
    createdAt: '2024-01-19 15:20:00'
  }
])

// 用户统计数据
const userStats = ref({
  totalUsers: 1234,
  activeUsers: 567,
  newUsersToday: 23,
  loginRate: 78
})

// 用户表单
const userForm = ref({
  username: '',
  email: '',
  nickname: '',
  password: '',
  roles: []
})

const userFormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  roles: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const userFormRef = ref()

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true
  try {
    // 模拟数据
    users.value = [
      {
        id: 1,
        username: 'admin',
        email: 'admin@example.com',
        nickname: '管理员',
        roles: ['ADMIN'],
        isActive: true,
        lastLoginTime: '2024-01-20 10:30:00',
        createdAt: '2024-01-01 00:00:00'
      },
      {
        id: 2,
        username: 'user001',
        email: 'user001@example.com',
        nickname: '张三',
        roles: ['USER', 'LEARNER'],
        isActive: true,
        lastLoginTime: '2024-01-19 15:20:00',
        createdAt: '2024-01-15 10:00:00'
      }
    ]
    totalUsers.value = 2
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 查看用户详情
const viewUserDetail = (user) => {
  selectedUser.value = user
  userDetailDialogVisible.value = true
}

// 编辑用户
const editUser = (user) => {
  userForm.value = {
    username: user.username,
    email: user.email,
    nickname: user.nickname || '',
    password: '',
    roles: user.roles || []
  }
  isEditMode.value = true
  userFormDialogVisible.value = true
}

// 显示创建用户对话框
const showCreateUserDialog = () => {
  userForm.value = {
    username: '',
    email: '',
    nickname: '',
    password: '',
    roles: []
  }
  isEditMode.value = false
  userFormDialogVisible.value = true
}

// 切换用户状态
const toggleUserStatus = async (user) => {
  try {
    const action = user.isActive ? '禁用' : '激活'
    await ElMessageBox.confirm(`确定要${action}用户 ${user.username} 吗？`, '确认操作')
    
    // 模拟API调用
    user.isActive = !user.isActive
    ElMessage.success(`用户${action}成功`)
  } catch (error) {
    console.log('取消操作')
  }
}

// 提交用户表单
const submitUserForm = async () => {
  try {
    await userFormRef.value.validate()
    
    // 模拟API调用
    if (isEditMode.value) {
      ElMessage.success('用户更新成功')
    } else {
      ElMessage.success('用户创建成功')
    }
    
    userFormDialogVisible.value = false
    fetchUsers()
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

// 显示创建角色对话框
const showCreateRoleDialog = () => {
  ElMessage.info('创建角色功能开发中...')
}

// 编辑角色
const editRole = (role) => {
  ElMessage.info('编辑角色功能开发中...')
}

// 管理权限
const managePermissions = (role) => {
  ElMessage.info('权限管理功能开发中...')
}

// 查看帖子
const viewPost = (post) => {
  ElMessage.info('查看帖子功能开发中...')
}

// 删除帖子
const deletePost = async (post) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子 "${post.title}" 吗？`, '确认删除')
    ElMessage.success('帖子删除成功')
  } catch (error) {
    console.log('取消删除')
  }
}

// 分页处理
const handleSizeChange = (val) => {
  pageSize.value = val
  fetchUsers()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchUsers()
}

// 页面加载时获取数据
onMounted(() => {
  fetchUsers()
})
</script>

<style scoped lang="scss">
.user-management-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 70px);
}

.page-header {
  margin-bottom: 30px;
  
  .page-title {
    font-size: 28px;
    font-weight: 600;
    color: #1e3a8a;
    margin-bottom: 10px;
  }
  
  .page-description {
    font-size: 16px;
    color: #64748b;
  }
}

.page-content {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.user-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 30px;
  }
  
  :deep(.el-tabs__item) {
    font-size: 16px;
    font-weight: 500;
  }
}

.toolbar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.tab-content {
  min-height: 400px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.community-stats, .stats-overview {
  margin-bottom: 30px;
}

.stat-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: #e0f2fe;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .el-icon {
    font-size: 24px;
    color: #0ea5e9;
  }
}

.stat-info {
  .stat-value {
    font-size: 24px;
    font-weight: 700;
    color: #1e3a8a;
  }
  
  .stat-label {
    font-size: 14px;
    color: #64748b;
  }
}

.community-posts {
  margin-top: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #1e3a8a;
}

.user-detail {
  padding: 20px 0;
}
</style>