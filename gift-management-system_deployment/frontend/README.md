# 前端部署目录

## 文件说明

此目录用于存放前端应用部署文件。

## 必需文件

1. **dist/** - 前端构建产物目录
   - 来源：通过 `npm run build` 构建生成
   - 包含：index.html、静态资源文件（JS、CSS、图片等）
   - 部署前请确保dist目录已正确生成

2. **Dockerfile.frontend** - Docker构建文件（已在config目录提供）

## 目录结构

```
frontend/
├── dist/                      # 前端构建产物（必需）
│   ├── index.html            # 入口HTML文件
│   ├── assets/               # 静态资源目录
│   │   ├── index-xxx.js      # JS文件
│   │   ├── index-xxx.css     # CSS文件
│   │   └── ...
│   └── ...
└── Dockerfile.frontend       # Docker构建文件
```

## 部署步骤

### 方式一：直接放置dist目录

```bash
# 将构建好的dist目录复制到此目录
cp -r /path/to/dist .

# 设置目录权限
chmod -R 755 dist/
```

### 方式二：解压tar.gz包

```bash
# 如果前端包是压缩格式
tar -xzvf frontend-dist.tar.gz

# 确保解压后目录名为dist
ls -la dist/
```

### 方式三：使用Docker构建

```bash
# 从项目根目录构建前端
cd /path/to/gift-management-system/frontend
npm install
npm run build

# 复制dist目录到部署目录
cp -r dist/ /opt/gift-management-system_deployment/frontend/
```

## 验证前端资源

```bash
# 检查关键文件是否存在
ls -la dist/index.html
ls -la dist/assets/

# 检查文件大小（确保构建完整）
du -sh dist/

# 查看index.html内容
cat dist/index.html | head -20
```

## 关键文件检查清单

部署前请确认以下文件存在：

- [ ] dist/index.html - 入口HTML文件
- [ ] dist/assets/ - 静态资源目录
- [ ] dist/assets/index-*.js - 主JS文件
- [ ] dist/assets/index-*.css - 主CSS文件
- [ ] dist/assets/*.svg/png - 图标和图片资源

## 注意事项

1. dist目录通常包含多个子目录和文件，确保完整复制
2. 文件路径区分大小写，确保大小写正确
3. 建议使用Nginx或Docker部署静态资源
4. 生产环境建议启用Gzip压缩和浏览器缓存
