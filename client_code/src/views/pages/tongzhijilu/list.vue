<template>
	<div class="notification-list">
		<div class="notification-header">
			<h3>我的通知</h3>
			<el-badge :value="unreadCount" :hidden="unreadCount==0">
				<el-button type="primary" size="small" @click="markAllAsRead" :disabled="unreadCount==0">
					全部标记为已读
				</el-button>
			</el-badge>
		</div>
		
		<el-empty v-if="!list || list.length==0" description="暂无通知"></el-empty>
		
		<div v-else class="notification-items">
			<div 
				v-for="item in list" 
				:key="item.id" 
				class="notification-item"
				:class="{ 'unread': item.jieshouzhuangtai == 0 && item.fasongzhuangtai == 1 }"
				@click="viewDetail(item)">
				<div class="notification-icon">
					<el-icon v-if="item.tongzhileixing==1" class="success"><CircleCheck /></el-icon>
					<el-icon v-else-if="item.tongzhileixing==2" class="warning"><Warning /></el-icon>
					<el-icon v-else class="danger"><Bell /></el-icon>
				</div>
				<div class="notification-content">
					<div class="notification-title">
						<span v-if="item.tongzhileixing==1">预约成功通知</span>
						<span v-else-if="item.tongzhileixing==2">就诊前一天提醒</span>
						<span v-else-if="item.tongzhileixing==3">就诊当天提醒</span>
						<el-tag v-if="item.jieshouzhuangtai==0 && item.fasongzhuangtai==1" type="danger" size="small" effect="dark">未读</el-tag>
					</div>
					<div class="notification-text">{{item.tongzhineirong}}</div>
					<div class="notification-meta">
						<span class="time">
							<i class="el-icon-time"></i>
							{{item.fasongshijian || item.jihuafasongshijian}}
						</span>
						<el-tag v-if="item.fasongzhuangtai==0" type="info" size="small">待发送</el-tag>
						<el-tag v-else-if="item.fasongzhuangtai==1" type="success" size="small">已发送</el-tag>
						<el-tag v-else type="danger" size="small">发送失败</el-tag>
					</div>
				</div>
			</div>
		</div>
		
		<!-- 通知详情弹窗 -->
		<el-dialog title="通知详情" v-model="detailVisible" width="500px">
			<div v-if="currentItem" class="detail-content">
				<div class="detail-header">
					<el-icon v-if="currentItem.tongzhileixing==1" class="success large"><CircleCheck /></el-icon>
					<el-icon v-else-if="currentItem.tongzhileixing==2" class="warning large"><Warning /></el-icon>
					<el-icon v-else class="danger large"><Bell /></el-icon>
					<h4>
						<span v-if="currentItem.tongzhileixing==1">预约成功通知</span>
						<span v-else-if="currentItem.tongzhileixing==2">就诊前一天提醒</span>
						<span v-else-if="currentItem.tongzhileixing==3">就诊当天提醒</span>
					</h4>
				</div>
				<div class="detail-body">
					<p>{{currentItem.tongzhineirong}}</p>
				</div>
				<div class="detail-footer">
					<p><strong>预约编号：</strong>{{currentItem.yuyuebianhao}}</p>
					<p><strong>医生账号：</strong>{{currentItem.yishengzhanghao}}</p>
					<p><strong>计划发送时间：</strong>{{currentItem.jihuafasongshijian}}</p>
					<p v-if="currentItem.fasongshijian"><strong>实际发送时间：</strong>{{currentItem.fasongshijian}}</p>
					<p v-if="currentItem.jieshoushijian"><strong>接收时间：</strong>{{currentItem.jieshoushijian}}</p>
				</div>
			</div>
		</el-dialog>
	</div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { CircleCheck, Warning, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const context = getCurrentInstance()?.appContext.config.globalProperties;

const list = ref([])
const unreadCount = ref(0)
const detailVisible = ref(false)
const currentItem = ref(null)

// 获取通知列表
const getList = () => {
	context?.$http({
		url: 'notification/myNotifications',
		method: 'get'
	}).then(res => {
		if (res.data.code == 0) {
			list.value = res.data.data
		}
	})
}

// 获取未读数量
const getUnreadCount = () => {
	context?.$http({
		url: 'notification/unreadCount',
		method: 'get'
	}).then(res => {
		if (res.data.code == 0) {
			unreadCount.value = res.data.data
		}
	})
}

// 查看详情
const viewDetail = (item) => {
	currentItem.value = item
	detailVisible.value = true
	
	// 如果未接收，标记为已接收
	if (item.jieshouzhuangtai == 0 && item.fasongzhuangtai == 1) {
		context?.$http({
			url: `notification/receive/${item.id}`,
			method: 'get'
		}).then(() => {
			item.jieshouzhuangtai = 1
			item.jieshoushijian = new Date().toLocaleString()
			getUnreadCount()
		})
	}
}

// 全部标记为已读
const markAllAsRead = () => {
	const unreadIds = list.value
		.filter(item => item.jieshouzhuangtai == 0 && item.fasongzhuangtai == 1)
		.map(item => item.id)
	
	if (unreadIds.length == 0) return
	
	context?.$http({
		url: 'notification/receiveBatch',
		method: 'post',
		data: unreadIds
	}).then(res => {
		if (res.data.code == 0) {
			ElMessage.success('已全部标记为已读')
			getList()
			getUnreadCount()
		}
	})
}

onMounted(() => {
	getList()
	getUnreadCount()
})
</script>

<style lang="scss" scoped>
.notification-list {
	padding: 20px;
	background: #fff;
	border-radius: 8px;
	
	.notification-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20px;
		padding-bottom: 15px;
		border-bottom: 1px solid #eee;
		
		h3 {
			margin: 0;
			font-size: 18px;
			color: #333;
		}
	}
	
	.notification-items {
		.notification-item {
			display: flex;
			padding: 15px;
			border-bottom: 1px solid #f0f0f0;
			cursor: pointer;
			transition: background 0.3s;
			
			&:hover {
				background: #f5f7fa;
			}
			
			&.unread {
				background: #f0f9ff;
				
				&:hover {
					background: #e6f7ff;
				}
			}
			
			.notification-icon {
				margin-right: 15px;
				
				.el-icon {
					font-size: 24px;
					
					&.success {
						color: #67c23a;
					}
					
					&.warning {
						color: #e6a23c;
					}
					
					&.danger {
						color: #f56c6c;
					}
				}
			}
			
			.notification-content {
				flex: 1;
				
				.notification-title {
					display: flex;
					justify-content: space-between;
					align-items: center;
					margin-bottom: 8px;
					font-weight: bold;
					color: #333;
				}
				
				.notification-text {
					color: #666;
					font-size: 14px;
					line-height: 1.5;
					margin-bottom: 8px;
					overflow: hidden;
					text-overflow: ellipsis;
					display: -webkit-box;
					-webkit-line-clamp: 2;
					-webkit-box-orient: vertical;
				}
				
				.notification-meta {
					display: flex;
					justify-content: space-between;
					align-items: center;
					font-size: 12px;
					color: #999;
				}
			}
		}
	}
}

.detail-content {
	.detail-header {
		text-align: center;
		margin-bottom: 20px;
		
		.el-icon {
			font-size: 48px;
			margin-bottom: 10px;
			
			&.success {
				color: #67c23a;
			}
			
			&.warning {
				color: #e6a23c;
			}
			
			&.danger {
				color: #f56c6c;
			}
		}
		
		h4 {
			margin: 0;
			color: #333;
		}
	}
	
	.detail-body {
		background: #f5f7fa;
		padding: 15px;
		border-radius: 4px;
		margin-bottom: 20px;
		
		p {
			margin: 0;
			line-height: 1.6;
			color: #666;
		}
	}
	
	.detail-footer {
		p {
			margin: 8px 0;
			color: #666;
			font-size: 14px;
		}
	}
}
</style>
