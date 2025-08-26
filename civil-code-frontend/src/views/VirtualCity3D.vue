<template>
  <div class="virtual-city-3d">
    <!-- 3D场景容器 -->
    <div ref="threeContainer" class="three-container"></div>
    
    <!-- UI覆盖层 -->
    <div class="ui-overlay">
      <!-- 顶部信息栏 -->
      <div class="top-bar">
        <div class="location-info">
          <el-icon><Location /></el-icon>
          <span>{{ currentLocation }}</span>
        </div>
        <div class="time-info">
          <el-icon><Clock /></el-icon>
          <span>{{ currentTime }}</span>
        </div>
        <div class="weather-info">
          <el-icon><Sunny /></el-icon>
          <span>晴朗</span>
        </div>
      </div>

      <!-- 左侧任务面板 -->
      <div class="left-panel" :class="{ collapsed: !showLeftPanel }">
        <div class="panel-toggle" @click="showLeftPanel = !showLeftPanel">
          <el-icon><ArrowRight v-if="!showLeftPanel" /><ArrowLeft v-else /></el-icon>
        </div>
        
        <div class="panel-content" v-show="showLeftPanel">
          <h3>当前任务</h3>
          <div class="task-card" v-for="task in currentTasks" :key="task.id">
            <div class="task-icon">{{ task.icon }}</div>
            <div class="task-info">
              <h4>{{ task.title }}</h4>
              <p>{{ task.description }}</p>
              <div class="task-progress">
                <el-progress :percentage="task.progress" :show-text="false" />
                <span>{{ task.progress }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧法律知识面板 -->
      <div class="right-panel" :class="{ collapsed: !showRightPanel }">
        <div class="panel-toggle" @click="showRightPanel = !showRightPanel">
          <el-icon><ArrowLeft v-if="!showRightPanel" /><ArrowRight v-else /></el-icon>
        </div>
        
        <div class="panel-content" v-show="showRightPanel">
          <h3>法律知识</h3>
          <div class="knowledge-card" v-if="currentKnowledge">
            <div class="knowledge-title">{{ currentKnowledge.title }}</div>
            <div class="knowledge-content">{{ currentKnowledge.content }}</div>
            <div class="knowledge-article">
              <strong>相关条文：</strong>{{ currentKnowledge.article }}
            </div>
          </div>
        </div>
      </div>

      <!-- 底部控制栏 -->
      <div class="bottom-bar">
        <div class="movement-hint">
          <div class="hint-item">
            <kbd>W</kbd><kbd>A</kbd><kbd>S</kbd><kbd>D</kbd>
            <span>移动</span>
          </div>
          <div class="hint-item">
            <kbd>鼠标</kbd>
            <span>视角</span>
          </div>
          <div class="hint-item">
            <kbd>E</kbd>
            <span>互动</span>
          </div>
        </div>
        
        <div class="action-buttons">
          <el-button type="primary" @click="openMap">
            <el-icon><Map /></el-icon>
            地图
          </el-button>
          <el-button type="success" @click="openInventory">
            <el-icon><Briefcase /></el-icon>
            背包
          </el-button>
          <el-button type="warning" @click="openSettings">
            <el-icon><Setting /></el-icon>
            设置
          </el-button>
        </div>
      </div>

      <!-- 交互提示 -->
      <div class="interaction-hint" v-show="showInteractionHint">
        <div class="hint-content">
          <el-icon><Mouse /></el-icon>
          <span>按 E 键与 {{ interactionTarget }} 互动</span>
        </div>
      </div>

      <!-- 对话框 -->
      <div class="dialogue-box" v-show="showDialogue">
        <div class="dialogue-character">
          <div class="character-avatar">👨‍⚖️</div>
          <span class="character-name">{{ currentDialogue.name }}</span>
        </div>
        <div class="dialogue-content">
          <p>{{ currentDialogue.text }}</p>
        </div>
        <div class="dialogue-options">
          <el-button 
            v-for="option in currentDialogue.options" 
            :key="option.id"
            @click="selectDialogueOption(option)"
            :type="option.type || 'default'"
          >
            {{ option.text }}
          </el-button>
        </div>
      </div>
    </div>

    <!-- 地图弹窗 -->
    <el-dialog v-model="showMapDialog" title="虚拟法律城市地图" width="80%" center>
      <div class="city-map">
        <div class="map-container">
          <svg viewBox="0 0 800 600" class="map-svg">
            <!-- 街道 -->
            <g class="streets">
              <line x1="0" y1="200" x2="800" y2="200" stroke="#666" stroke-width="8"/>
              <line x1="0" y1="400" x2="800" y2="400" stroke="#666" stroke-width="8"/>
              <line x1="200" y1="0" x2="200" y2="600" stroke="#666" stroke-width="8"/>
              <line x1="400" y1="0" x2="400" y2="600" stroke="#666" stroke-width="8"/>
              <line x1="600" y1="0" x2="600" y2="600" stroke="#666" stroke-width="8"/>
            </g>
            
            <!-- 建筑物 -->
            <g class="buildings">
              <rect x="50" y="50" width="100" height="100" fill="#8b5cf6" rx="5"/>
              <text x="100" y="105" text-anchor="middle" fill="white" font-size="12">法院</text>
              
              <rect x="250" y="50" width="100" height="100" fill="#3b82f6" rx="5"/>
              <text x="300" y="105" text-anchor="middle" fill="white" font-size="12">律师所</text>
              
              <rect x="450" y="50" width="100" height="100" fill="#10b981" rx="5"/>
              <text x="500" y="105" text-anchor="middle" fill="white" font-size="12">公证处</text>
              
              <rect x="650" y="50" width="100" height="100" fill="#f59e0b" rx="5"/>
              <text x="700" y="105" text-anchor="middle" fill="white" font-size="12">银行</text>
            </g>
            
            <!-- 玩家位置 -->
            <circle :cx="playerPosition.x" :cy="playerPosition.y" r="8" fill="#ff0000">
              <animate attributeName="r" values="8;12;8" dur="2s" repeatCount="indefinite"/>
            </circle>
          </svg>
        </div>
      </div>
    </el-dialog>

    <!-- 设置弹窗 -->
    <el-dialog v-model="showSettingsDialog" title="3D场景设置" width="60%" center>
      <div class="settings-content">
        <el-form :model="settings" label-width="120px">
          <el-form-item label="图形质量">
            <el-select v-model="settings.quality" @change="updateQuality">
              <el-option label="低" value="low" />
              <el-option label="中" value="medium" />
              <el-option label="高" value="high" />
              <el-option label="超高" value="ultra" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="视野角度">
            <el-slider v-model="settings.fov" :min="60" :max="120" @change="updateFOV" />
          </el-form-item>
          
          <el-form-item label="鼠标灵敏度">
            <el-slider v-model="settings.mouseSensitivity" :min="0.1" :max="2" :step="0.1" />
          </el-form-item>
          
          <el-form-item label="音效音量">
            <el-slider v-model="settings.soundVolume" :min="0" :max="100" />
          </el-form-item>
          
          <el-form-item label="环境音乐">
            <el-switch v-model="settings.backgroundMusic" />
          </el-form-item>
          
          <el-form-item label="显示FPS">
            <el-switch v-model="settings.showFPS" />
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>