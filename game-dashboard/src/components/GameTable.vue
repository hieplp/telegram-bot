<script setup lang="ts">
import GameType from "../types/GameType.ts";
import GameRow from "./GameRow.vue";

const {
  games,
  completedGames,
} = defineProps<{
  games: GameType[],
  completedGames: string[],
}>();

</script>

<template>
  <table class="table table-zebra table-xs w-full">
    <!-- Header -->
    <thead>
    <tr>
      <th class="text-center">Status</th>
      <th>No.</th>
      <th>Name</th>
      <th>Link</th>
    </tr>
    </thead>
    <!-- End of Header -->

    <!-- Body -->
    <tbody>
    <GameRow
        v-for="(game, index) in games"
        :index="index"
        :key="game.name"
        :game="game"
        :completed-games="completedGames"
    />
    </tbody>
    <!-- End of Body -->

  </table>
</template>

<style scoped>

</style>