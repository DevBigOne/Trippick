<template>
  <div class="min-h-screen bg-gray-50 py-12 px-4 sm:px-6 lg:px-8">
    <div class="max-w-4xl mx-auto">
      <h1 class="text-3xl font-bold text-gray-900 mb-8">관리자 대시보드</h1>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
        <!-- 데이터 관리 카드 -->
        <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
          <div class="flex items-center mb-4">
            <div class="p-2 bg-blue-100 rounded-lg text-blue-600 mr-3">
              <DatabaseIcon class="w-6 h-6" />
            </div>
            <h2 class="text-xl font-semibold">공공데이터 관리</h2>
          </div>
          <p class="text-gray-600 mb-6">
            TourAPI로부터 최신 관광지 정보를 가져와 데이터베이스를 동기화합니다.
            이 작업은 수천 개의 데이터를 처리하므로 백그라운드에서 진행됩니다.
          </p>

          <!-- API 키 입력 필드 추가 -->
          <div class="mb-4">
            <label class="block text-sm font-medium text-gray-700 mb-1">TourAPI Service Key (Decoding Key)</label>
            <input 
              v-model="serviceKey"
              type="password"
              placeholder="API 키를 붙여넣으세요"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none transition-all"
            />
          </div>

          <button
            @click="handleSync"
            :disabled="isSyncing || !serviceKey"
            class="w-full py-2 px-4 bg-blue-600 hover:bg-blue-700 text-white font-medium rounded-lg transition-colors disabled:bg-gray-300 disabled:cursor-not-allowed"
          >
            {{ isSyncing ? '동기화 진행 중...' : '공공데이터 동기화 시작' }}
          </button>
        </div>

        <!-- 추후 추가될 관리 기능들 -->
        <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 opacity-50">
          <div class="flex items-center mb-4">
            <div class="p-2 bg-purple-100 rounded-lg text-purple-600 mr-3">
              <UsersIcon class="w-6 h-6" />
            </div>
            <h2 class="text-xl font-semibold">사용자 관리</h2>
          </div>
          <p class="text-gray-600 mb-6">사용자 계정 상태 및 신고 내역을 관리합니다. (준비 중)</p>
          <button disabled class="w-full py-2 px-4 bg-gray-200 text-gray-500 rounded-lg cursor-not-allowed">
            관리 페이지 이동
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { Database as DatabaseIcon, Users as UsersIcon } from 'lucide-vue-next';
import { syncTourApi } from '@/api/admin';

const isSyncing = ref(false);
const serviceKey = ref('');

const handleSync = async () => {
  if (!serviceKey.value) {
    alert('API 키를 입력해주세요.');
    return;
  }

  if (!confirm('공공데이터 동기화를 시작하시겠습니까? 데이터 양에 따라 시간이 걸릴 수 있습니다.')) return;

  isSyncing.value = true;
  try {
    const result = await syncTourApi(serviceKey.value);
    alert(result.message || '동기화가 시작되었습니다. 서버 로그를 확인해주세요.');
    serviceKey.value = ''; // 보안을 위해 요청 후 키 삭제
  } catch (error: any) {
    console.error('Sync failed:', error);
    alert(error.response?.data?.message || '동기화 요청 중 오류가 발생했습니다.');
  } finally {
    isSyncing.value = false;
  }
};
</script>