<script setup lang="ts">
import GameTable from "../components/GameTable.vue";
import mainGames from "../data/main-games.json";
import agedGames from "../data/age-games.json";
import tapGames from "../data/tap-games.json";
import GameType from "../types/GameType.ts";
import {onMounted, ref} from "vue";

const completedGames = ref<string[]>([]);

//
onMounted(() => {
  const storedGames = localStorage.getItem("completedGames");

  // If there are no games stored, create an empty array
  completedGames.value = storedGames ? JSON.parse(storedGames) : [];

  // Log the completed games
  console.log(completedGames.value);
});

//
function completeGame(game: GameType) {
  // Add the game to the array
  completedGames.value.push(game.name);

  // Save the array to local storage
  localStorage.setItem("completedGames", JSON.stringify(completedGames));
}

</script>

<template>
  <div class="container mx-auto">

    <h1 class="my-6 text-2xl font-bold">Telegram Games</h1>

    <div role="tablist" class="tabs tabs-lifted w-full">

      <!-- Main Tab -->
      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Main" checked/>
      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">
        <GameTable
            :games="mainGames"
            :completedGames="completedGames"
            :completeGame="completeGame"
        />
      </div>

      <!-- Age Tab -->
      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Age"/>
      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">
        <GameTable
            :games="agedGames"
            :completedGames="completedGames"
            :completeGame="completeGame"
        />
      </div>

      <!-- Tap Tab -->
      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Tap"/>
      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">
        <GameTable
            :games="tapGames"
            :completedGames="completedGames"
            :completeGame="completeGame"
        />
      </div>

      <!-- Others -->
      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Others"/>
      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">
        Tab content 3
      </div>

    </div>

  </div>
</template>

<style scoped>

</style>