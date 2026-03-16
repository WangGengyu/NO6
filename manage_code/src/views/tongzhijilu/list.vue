<template>
	<div>
		<div class="center_view">
			<div class="list_search_view">
				<el-form :model="searchQuery" class="search_form" >
					<div class="search_view">
						<div class="search_label">
							预约编号：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.yuyuebianhao" placeholder="预约编号"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							用户账号：
						</div>
						<div class="search_box">
							<el-input class="search_inp" v-model="searchQuery.zhanghao" placeholder="用户账号"
								clearable>
							</el-input>
						</div>
					</div>
					<div class="search_view">
						<div class="search_label">
							发送状态：
						</div>
						<div class="search_box">
							<el-select
								class="search_sel"
								clearable
								v-model="searchQuery.fasongzhuangtai"
								placeholder="发送状态"
								>
								<el-option label="待发送" value="0"></el-option>
								<el-option label="发送成功" value="1"></el-option>
								<el-option label="发送失败" value="2"></el-option>
							</el-select>
						</div>
					</div>
					<div class="search_btn_view">
						<el-button class="search_btn" type="primary" @click="searchClick()" size="small">搜索</el-button>
					</div>
				</el-form>
				<div class="btn_view">
					<el-button class="add_btn" type="success" @click="addClick" v-if="btnAuth('tongzhijilu','新增')">
						<i class="iconfont icon-xinzeng1"></i>
						新增
					</el-button>
					<el-button class="del_btn" type="danger" :disabled="selRows.length?false:true" @click="delClick(null)"  v-if="btnAuth('tongzhijilu','删除')">
						<i class="iconfont icon-shanchu4"></i>
						删除
					</el-button>
					<el-button class="statis_btn" type="warning" @click="statisticsClick" v-if="btnAuth('tongzhijilu','统计')">
						<i class="iconfont icon-bar-chart--line"></i>
						发送统计
					</el-button>
				</div>
			</div>
			<el-table
				v-loading="listLoading"
				border
				:stripe='false'
				@selection-change="handleSelectionChange"
				ref="table"
				v-if="btnAuth('tongzhijilu','查看')"
				:data="list"
				@row-click="listChange">
				<el-table-column :resizable='true' align="left" header-align="left" type="selection" width="55" />
				<el-table-column label="序号" width="70" :resizable='true' align="left" header-align="left">
					<template #default="scope">{{ (listQuery.page-1)*listQuery.limit+scope.$index + 1}}</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="yuyuebianhao"
					label="预约编号">
					<template #default="scope">
						{{scope.row.yuyuebianhao}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhileixing"
					label="通知类型">
					<template #default="scope">
						<el-tag v-if="scope.row.tongzhileixing==1" type="success">预约成功通知</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==2" type="warning">就诊前一天提醒</el-tag>
						<el-tag v-else-if="scope.row.tongzhileixing==3" type="danger">就诊当天提醒</el-tag>
						<el-tag v-else>未知</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="zhanghao"
					label="用户账号">
					<template #default="scope">
						{{scope.row.zhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="yishengzhanghao"
					label="医生账号">
					<template #default="scope">
						{{scope.row.yishengzhanghao}}
					</template>
				</el-table-column>
				<el-table-column min-width="200"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="tongzhineirong"
					label="通知内容">
					<template #default="scope">
						<el-tooltip :content="scope.row.tongzhineirong" placement="top">
							<div class="text-ellipsis">{{scope.row.tongzhineirong}}</div>
						</el-tooltip>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongzhuangtai"
					label="发送状态">
					<template #default="scope">
						<el-tag v-if="scope.row.fasongzhuangtai==0" type="info">待发送</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==1" type="success">发送成功</el-tag>
						<el-tag v-else-if="scope.row.fasongzhuangtai==2" type="danger">发送失败</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jieshouzhuangtai"
					label="接收状态">
					<template #default="scope">
						<el-tag v-if="scope.row.jieshouzhuangtai==0" type="info">未接收</el-tag>
						<el-tag v-else-if="scope.row.jieshouzhuangtai==1" type="success">已接收</el-tag>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="chongshicishu"
					label="重试次数">
					<template #default="scope">
						{{scope.row.chongshicishu}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="shibaiyuanyin"
					label="失败原因">
					<template #default="scope">
						<span v-if="scope.row.shibaiyuanyin" style="color: red;">{{scope.row.shibaiyuanyin}}</span>
						<span v-else>-</span>
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="jihuafasongshijian"
					label="计划发送时间">
					<template #default="scope">
						{{scope.row.jihuafasongshijian}}
					</template>
				</el-table-column>
				<el-table-column min-width="140"
					:resizable='true'
					:sortable='true'
					align="left"
					header-align="left"
					prop="fasongshijian"
					label="发送时间">
					<template #default="scope">
						{{scope.row.fasongshijian}}
					</template>
				</el-table-column>
				<el-table-column label="操作" width="200" :resizable='true' :sortable='true' align="left" header-align="left">
					<template #default="scope">
						<el-button class="view_btn" type="info" v-if=" btnAuth('tongzhijilu','查看')" @click="infoClick(scope.row.id)">
							<i class="iconfont icon-sousuo2"></i>
							查看
						</el-button>
						<el-button class="edit_btn" type="primary" @click="editClick(scope.row.id)" v-if=" btnAuth('tongzhijilu','修改')">
							<i class="iconfont icon-xiugai5"></i>
							修改
						</el-button>
						<el-button class="del_btn" type="danger" @click="delClick(scope.row.id)"  v-if="btnAuth('tongzhijilu','删除')">
							<i class="iconfont icon-shanchu4"></i>
							删除
						</el-button>
						<el-button v-if="scope.row.fasongzhuangtai==2 && btnAuth('tongzhijilu','重试')" type="warning" @click="retryClick(scope.row.id)">
							<i class="iconfont icon-refresh"></i>
							重试
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<el-pagination
				background
				:layout="layouts.join(',')"
				:total="total"
				:page-size="listQuery.limit"
                v-model:current-page="listQuery.page"
				prev-text="上一页"
				next-text="下一页"
				:hide-on-single-page="false"
				:style='{}'
				:page-sizes="[10, 20, 30, 40, 50, 100]"
				@size-change="sizeChange"
				@current-change="currentChange"  />
		</div>
		<formModel ref="formRef" @formModelChange="formModelChange"></formModel>
		
		<!-- 统计弹窗 -->
		<el-dialog title="通知发送统计" v-model="statisticsVisible" width="500px">
			<el-descriptions :column="1" border>
				<el-descriptions-item label="发送成功">{{statistics.successCount}}</el-descriptions-item>
				<el-descriptions-item label="发送失败">{{statistics.failedCount}}</el-descriptions-item>
				<el-descriptions-item label="待发送">{{statistics.pendingCount}}</el-descriptions-item>
				<el-descriptions-item label="已接收">{{statistics.receivedCount}}</el-descriptions-item>
			</el-descriptions>
		</el-dialog>
	</div>
</template>

<script setup>
	import axios from 'axios'
    import moment from "moment"
	import {
		reactive,
		ref,
		getCurrentInstance,
		nextTick,
		onMounted,
		watch,
		computed,
	} from 'vue'
	import {
		useRoute,
		useRouter
	} from 'vue-router'
	import {
		ElMessageBox
	} from 'element-plus'
	import {
		useStore
	} from 'vuex';
	const store = useStore()
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	import formModel from './formModel.vue'
	
	//基础信息
	const tableName = 'tongzhijilu'
	const formName = '通知记录'
	const route = useRoute()
	//基础信息
	
	//列表数据
	const list = ref(null)
	const listLoading = ref(false)
	const listQuery = reactive({
		page: 1,
		limit: 20,
	})
	const searchQuery = ref({})
	const selRows = ref([])
	//列表数据
	
	//统计弹窗
	const statisticsVisible = ref(false)
	const statistics = reactive({
		successCount: 0,
		failedCount: 0,
		pendingCount: 0,
		receivedCount: 0
	})
	
	const layouts = ref([
		"total",
		"prev",
		"pager",
		"next",
		"sizes",
		"jumper",
	])
	
	//查询
	const getList = () => {
		listLoading.value = true
		let params = JSON.parse(JSON.stringify(listQuery))
		params['sort'] = 'id'
		params['order'] = 'desc'
		if (searchQuery.value.yuyuebianhao && searchQuery.value.yuyuebianhao != '') {
			params['yuyuebianhao'] = `%${searchQuery.value.yuyuebianhao}%`
		}
		if (searchQuery.value.zhanghao && searchQuery.value.zhanghao != '') {
			params['zhanghao'] = `%${searchQuery.value.zhanghao}%`
		}
		if (searchQuery.value.fasongzhuangtai && searchQuery.value.fasongzhuangtai != '') {
			params['fasongzhuangtai'] = searchQuery.value.fasongzhuangtai
		}
		context?.$http({
			url: `tongzhijilu/page`,
			method: 'get',
			params: params
		}).then(res => {
			listLoading.value = false
			list.value = res.data.data.list
			total.value = res.data.data.total
		})
	}
	
	//统计
	const statisticsClick = () => {
		context?.$http({
			url: `tongzhijilu/statistics`,
			method: 'get'
		}).then(res => {
			Object.assign(statistics, res.data.data)
			statisticsVisible.value = true
		})
	}
	
	//重试发送
	const retryClick = (id) => {
		ElMessageBox.confirm(`确定要重试发送该通知吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `tongzhijilu/retry/${id}`,
				method: 'get'
			}).then(res => {
				context?.$toolUtil.message(res.data.msg, 'success')
				getList()
			})
		})
	}
	
	//删除
	const delClick = (id) => {
		let ids = ref([])
		if (id) {
			ids.value = [id]
		} else {
			if (selRows.value.length) {
				for (let x in selRows.value) {
					ids.value.push(selRows.value[x].id)
				}
			} else {
				context?.$toolUtil.message('请选择要删除的数据', 'error')
				return false
			}
		}
		ElMessageBox.confirm(`确定要删除选中的数据吗？`, '提示', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			type: 'warning',
		}).then(() => {
			context?.$http({
				url: `tongzhijilu/delete`,
				method: 'post',
				data: ids.value
			}).then(res => {
				context?.$toolUtil.message('删除成功', 'success')
				getList()
			})
		})
	}
	
	//多选
	const handleSelectionChange = (e) => {
		selRows.value = e
	}
	
	//列表数据
	//分页
	const total = ref(0)
	const sizeChange = (size) => {
		listQuery.limit = size
		getList()
	}
	const currentChange = (page) => {
		listQuery.page = page
		getList()
	}
	//分页
	
	//搜索
	const searchClick = () => {
		listQuery.page = 1
		getList()
	}
	
	//表单
	const formRef = ref(null)
	const formModelChange = () => {
		getList()
	}
	const addClick = () => {
		formRef.value.init()
	}
	const editClick = (id=null) => {
		if(id){
			formRef.value.init(id,'edit')
		}
	}
	const infoClick = (id=null) => {
		if(id){
			formRef.value.init(id,'info')
		}
	}
	
	//表单
	
	//权限验证
	const btnAuth = (e,a)=>{
		return context?.$toolUtil.isAuth(e,a)
	}
	
	onMounted(()=>{
		getList()
	})
</script>

<style lang="scss" scoped>
	.text-ellipsis {
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
		max-width: 200px;
	}
</style>
