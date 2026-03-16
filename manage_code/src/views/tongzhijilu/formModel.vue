<template>
	<el-dialog :title="formTitle" v-model="formVisible" :before-close="formVisibleClose" width="600px">
		<el-form ref="formRef" :model="form" label-width="120px">
			<el-form-item label="预约编号" prop="yuyuebianhao">
				<el-input v-model="form.yuyuebianhao" placeholder="预约编号" :disabled="formDisabled"></el-input>
			</el-form-item>
			<el-form-item label="通知类型" prop="tongzhileixing">
				<el-select v-model="form.tongzhileixing" placeholder="通知类型" :disabled="formDisabled">
					<el-option label="预约成功通知" :value="1"></el-option>
					<el-option label="就诊前一天提醒" :value="2"></el-option>
					<el-option label="就诊当天提醒" :value="3"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="用户账号" prop="zhanghao">
				<el-input v-model="form.zhanghao" placeholder="用户账号" :disabled="formDisabled"></el-input>
			</el-form-item>
			<el-form-item label="医生账号" prop="yishengzhanghao">
				<el-input v-model="form.yishengzhanghao" placeholder="医生账号" :disabled="formDisabled"></el-input>
			</el-form-item>
			<el-form-item label="通知内容" prop="tongzhineirong">
				<el-input v-model="form.tongzhineirong" type="textarea" :rows="4" placeholder="通知内容" :disabled="formDisabled"></el-input>
			</el-form-item>
			<el-form-item label="发送状态" prop="fasongzhuangtai">
				<el-select v-model="form.fasongzhuangtai" placeholder="发送状态" :disabled="formDisabled">
					<el-option label="待发送" :value="0"></el-option>
					<el-option label="发送成功" :value="1"></el-option>
					<el-option label="发送失败" :value="2"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="接收状态" prop="jieshouzhuangtai">
				<el-select v-model="form.jieshouzhuangtai" placeholder="接收状态" :disabled="formDisabled">
					<el-option label="未接收" :value="0"></el-option>
					<el-option label="已接收" :value="1"></el-option>
				</el-select>
			</el-form-item>
			<el-form-item label="重试次数" prop="chongshicishu">
				<el-input-number v-model="form.chongshicishu" :min="0" :disabled="formDisabled"></el-input-number>
			</el-form-item>
			<el-form-item label="失败原因" prop="shibaiyuanyin">
				<el-input v-model="form.shibaiyuanyin" type="textarea" :rows="2" placeholder="失败原因" :disabled="formDisabled"></el-input>
			</el-form-item>
			<el-form-item label="计划发送时间" prop="jihuafasongshijian">
				<el-date-picker
					v-model="form.jihuafasongshijian"
					type="datetime"
					placeholder="计划发送时间"
					value-format="YYYY-MM-DD HH:mm:ss"
					:disabled="formDisabled">
				</el-date-picker>
			</el-form-item>
		</el-form>
		<template #footer>
			<span class="dialog-footer">
				<el-button @click="formVisibleClose">取 消</el-button>
				<el-button type="primary" @click="save" v-if="!formDisabled">确 定</el-button>
			</span>
		</template>
	</el-dialog>
</template>

<script setup>
import {
	ref,
	reactive,
	getCurrentInstance,
	onMounted,
} from 'vue'

const context = getCurrentInstance()?.appContext.config.globalProperties;

const formRef = ref(null)
const formVisible = ref(false)
const formTitle = ref('')
const formDisabled = ref(false)
const form = reactive({
	id: '',
	yuyuebianhao: '',
	tongzhileixing: 1,
	zhanghao: '',
	yishengzhanghao: '',
	tongzhineirong: '',
	fasongzhuangtai: 0,
	jieshouzhuangtai: 0,
	chongshicishu: 0,
	shibaiyuanyin: '',
	jihuafasongshijian: ''
})

const emit = defineEmits(['formModelChange'])

// 初始化
const init = (id = null, type = '') => {
	formVisible.value = true
	if (id) {
		if (type == 'edit') {
			formTitle.value = '修改通知记录'
			formDisabled.value = false
		} else if (type == 'info') {
			formTitle.value = '查看通知记录'
			formDisabled.value = true
		}
		// 获取详情
		context?.$http({
			url: `tongzhijilu/info/${id}`,
			method: 'get'
		}).then(res => {
			Object.assign(form, res.data.data)
		})
	} else {
		formTitle.value = '新增通知记录'
		formDisabled.value = false
		// 重置表单
		Object.assign(form, {
			id: '',
			yuyuebianhao: '',
			tongzhileixing: 1,
			zhanghao: '',
			yishengzhanghao: '',
			tongzhineirong: '',
			fasongzhuangtai: 0,
			jieshouzhuangtai: 0,
			chongshicishu: 0,
			shibaiyuanyin: '',
			jihuafasongshijian: ''
		})
	}
}

// 关闭弹窗
const formVisibleClose = () => {
	formVisible.value = false
	formRef.value?.resetFields()
}

// 保存
const save = () => {
	formRef.value?.validate((valid) => {
		if (valid) {
			let url = form.id ? 'tongzhijilu/update' : 'tongzhijilu/save'
			let method = form.id ? 'post' : 'post'
			context?.$http({
				url: url,
				method: method,
				data: form
			}).then(res => {
				context?.$toolUtil.message(res.data.msg, 'success')
				formVisibleClose()
				emit('formModelChange')
			})
		}
	})
}

defineExpose({
	init
})
</script>

<style lang="scss" scoped>
</style>
