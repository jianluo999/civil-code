// 法律美学组件类型定义

// 场景情感类型
export interface SceneEmotion {
  type: 'solemn' | 'warm' | 'tense' | 'harmonious' | 'mysterious' | 'hopeful'
  intensity: number // 0-1
  primaryColor: string
  secondaryColor: string
  lightDirection: number // 0-360 degrees
  particleCount: number
}

// 法律概念类型
export interface LegalConcept {
  type: 'right' | 'obligation' | 'justice' | 'relationship'
  name: string
  description: string
  icon: string
  intensity?: number
  emotion?: 'solemn' | 'warm' | 'harmonious' | 'tense'
  nodes?: Array<{ x: number; y: number; label: string }>
  connections?: Array<{ path: string }>
  ancientWisdom?: AncientWisdom
}

// 古代智慧类型
export interface AncientWisdom {
  dynasty: string
  quote: string
  author: string
  context: string
  essence: string
}

// 法理诗句类型
export interface LegalPoetry {
  verse: string
  legalConcept: string
  modernInterpretation: string
  createdAt: Date
  emotion: 'solemn' | 'warm' | 'harmonious' | 'inspiring'
  rhythm: {
    pattern: string
    beats: number[]
  }
}

// 书法笔画类型
export interface CalligraphyStroke {
  path: string
  width: number
}

// 正义天平权重类型
export interface JusticeWeight {
  left: number
  right: number
}

// 法律美学主题类型
export interface LegalAestheticTheme {
  name: string
  colors: {
    primary: string
    secondary: string
    accent: string
    background: string
  }
  typography: {
    fontFamily: string
    fontSize: {
      small: string
      medium: string
      large: string
      xlarge: string
    }
  }
  spacing: {
    small: string
    medium: string
    large: string
    xlarge: string
  }
  shadows: {
    light: string
    medium: string
    heavy: string
  }
  animations: {
    duration: {
      fast: string
      medium: string
      slow: string
    }
    easing: {
      ease: string
      easeIn: string
      easeOut: string
      easeInOut: string
    }
  }
}

// 法律美学配置类型
export interface LegalAestheticConfig {
  theme: LegalAestheticTheme
  enableAnimations: boolean
  enableParticles: boolean
  enableSoundEffects: boolean
  culturalElements: {
    showCalligraphy: boolean
    showSeals: boolean
    showAncientWisdom: boolean
    preferredDynasty: string
  }
  accessibility: {
    reduceMotion: boolean
    highContrast: boolean
    largeText: boolean
  }
}

// 法律美学事件类型
export interface LegalAestheticEvent {
  type: 'justice-balance' | 'concept-visualize' | 'poetry-generate' | 'scene-transition'
  data: any
  timestamp: Date
  source: string
}

// 法律美学工具函数类型
export interface LegalAestheticUtils {
  generatePoetry: (concept: string, emotion: string) => LegalPoetry
  findAncientWisdom: (concept: string) => AncientWisdom | null
  calculateJusticeBalance: (leftWeight: number, rightWeight: number) => {
    balance: number
    tilt: number
    state: 'balanced' | 'unbalanced'
  }
  createEmotionalScene: (emotion: SceneEmotion) => {
    particles: Array<{ x: number; y: number; color: string }>
    lighting: { intensity: number; direction: number }
    atmosphere: { mood: string; intensity: number }
  }
}

// 预定义的法律美学主题
export const LEGAL_AESTHETIC_THEMES: Record<string, LegalAestheticTheme> = {
  classical: {
    name: '古典庄严',
    colors: {
      primary: '#374151',
      secondary: '#6b7280',
      accent: '#d1d5db',
      background: '#f9fafb'
    },
    typography: {
      fontFamily: '"KaiTi", "SimKai", serif',
      fontSize: {
        small: '12px',
        medium: '16px',
        large: '20px',
        xlarge: '28px'
      }
    },
    spacing: {
      small: '8px',
      medium: '16px',
      large: '24px',
      xlarge: '32px'
    },
    shadows: {
      light: '0 1px 3px rgba(0, 0, 0, 0.1)',
      medium: '0 4px 6px rgba(0, 0, 0, 0.1)',
      heavy: '0 10px 15px rgba(0, 0, 0, 0.1)'
    },
    animations: {
      duration: {
        fast: '0.2s',
        medium: '0.5s',
        slow: '1s'
      },
      easing: {
        ease: 'ease',
        easeIn: 'ease-in',
        easeOut: 'ease-out',
        easeInOut: 'ease-in-out'
      }
    }
  },
  modern: {
    name: '现代简约',
    colors: {
      primary: '#1e3a8a',
      secondary: '#3b82f6',
      accent: '#93c5fd',
      background: '#f8fafc'
    },
    typography: {
      fontFamily: '"Inter", "PingFang SC", sans-serif',
      fontSize: {
        small: '14px',
        medium: '16px',
        large: '20px',
        xlarge: '32px'
      }
    },
    spacing: {
      small: '8px',
      medium: '16px',
      large: '24px',
      xlarge: '40px'
    },
    shadows: {
      light: '0 1px 2px rgba(0, 0, 0, 0.05)',
      medium: '0 4px 6px rgba(0, 0, 0, 0.07)',
      heavy: '0 20px 25px rgba(0, 0, 0, 0.1)'
    },
    animations: {
      duration: {
        fast: '0.15s',
        medium: '0.3s',
        slow: '0.8s'
      },
      easing: {
        ease: 'cubic-bezier(0.4, 0, 0.2, 1)',
        easeIn: 'cubic-bezier(0.4, 0, 1, 1)',
        easeOut: 'cubic-bezier(0, 0, 0.2, 1)',
        easeInOut: 'cubic-bezier(0.4, 0, 0.2, 1)'
      }
    }
  },
  warm: {
    name: '温馨和谐',
    colors: {
      primary: '#92400e',
      secondary: '#d97706',
      accent: '#fbbf24',
      background: '#fffbeb'
    },
    typography: {
      fontFamily: '"Source Han Sans", "PingFang SC", sans-serif',
      fontSize: {
        small: '13px',
        medium: '16px',
        large: '22px',
        xlarge: '30px'
      }
    },
    spacing: {
      small: '6px',
      medium: '14px',
      large: '22px',
      xlarge: '36px'
    },
    shadows: {
      light: '0 1px 3px rgba(146, 64, 14, 0.1)',
      medium: '0 4px 6px rgba(146, 64, 14, 0.15)',
      heavy: '0 10px 15px rgba(146, 64, 14, 0.2)'
    },
    animations: {
      duration: {
        fast: '0.25s',
        medium: '0.6s',
        slow: '1.2s'
      },
      easing: {
        ease: 'ease',
        easeIn: 'ease-in',
        easeOut: 'ease-out',
        easeInOut: 'ease-in-out'
      }
    }
  }
}

// 预定义的情感场景
export const SCENE_EMOTIONS: Record<string, SceneEmotion> = {
  courtroom: {
    type: 'solemn',
    intensity: 0.9,
    primaryColor: '#374151',
    secondaryColor: '#6b7280',
    lightDirection: 270,
    particleCount: 20
  },
  family: {
    type: 'warm',
    intensity: 0.7,
    primaryColor: '#f59e0b',
    secondaryColor: '#fbbf24',
    lightDirection: 45,
    particleCount: 30
  },
  conflict: {
    type: 'tense',
    intensity: 0.8,
    primaryColor: '#ef4444',
    secondaryColor: '#f87171',
    lightDirection: 180,
    particleCount: 40
  },
  resolution: {
    type: 'harmonious',
    intensity: 0.6,
    primaryColor: '#059669',
    secondaryColor: '#34d399',
    lightDirection: 90,
    particleCount: 25
  }
}