<template>
  <div class="address-edit-page">
    <!-- 顶部导航 -->
    <van-nav-bar 
      :title="isEdit ? '编辑地址' : '新增地址'" 
      left-arrow 
      @click-left="$router.go(-1)"
    />

    <!-- 地址编辑表单 -->
    <van-address-edit
      :area-list="areaList"
      :address-info="addressInfo"
      show-postal
      show-set-default
      show-search-result
      :search-result="searchResult"
      @save="onSave"
      @delete="onDelete"
      @change-detail="onChangeDetail"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Dialog } from 'vant'
import { addAddress, updateAddress, deleteAddress, getAddressDetail } from '@/api/address'

const props = defineProps({
  id: String
})

const isEdit = !!props.id
const addressInfo = ref({})
const areaList = {} // 需要引入区域数据
const searchResult = ref([])

onMounted(async () => {
  if (isEdit) {
    try {
      const res = await getAddressDetail(props.id)
      const data = res.data
      addressInfo.value = {
        id: data.id,
        name: data.receiverName,
        tel: data.phone,
        province: data.province,
        city: data.city,
        county: data.district,
        addressDetail: data.detailAddress,
        postalCode: '',
        isDefault: data.isDefault === 1
      }
    } catch (error) {
      console.error('获取地址详情失败', error)
    }
  }
})

// 保存地址
const onSave = async (content) => {
  try {
    if (isEdit) {
      await updateAddress(props.id, {
        receiverName: content.name,
        phone: content.tel,
        province: content.province,
        city: content.city,
        district: content.county,
        detailAddress: content.addressDetail,
        isDefault: content.isDefault ? 1 : 0
      })
    } else {
      await addAddress({
        receiverName: content.name,
        phone: content.tel,
        province: content.province,
        city: content.city,
        district: content.county,
        detailAddress: content.addressDetail,
        isDefault: content.isDefault ? 1 : 0
      })
    }
    
    $router.back()
  } catch (error) {
    console.error('保存地址失败', error)
  }
}

// 删除地址
const onDelete = async () => {
  Dialog.confirm({
    message: '确定删除该地址吗？'
  }).then(async () => {
    try {
      await deleteAddress(props.id)
      $router.back()
    } catch (error) {
      console.error('删除地址失败', error)
    }
  }).catch(() => {
    // 取消删除
  })
}

// 详细地址变化
const onChangeDetail = (val) => {
  searchResult.value = val ? [{
    name: '黄龙万科中心',
    address: '杭州市西湖区'
  }] : []
}
</script>

<style scoped lang="scss">
.address-edit-page {
  padding-bottom: 50px;
}
</style>