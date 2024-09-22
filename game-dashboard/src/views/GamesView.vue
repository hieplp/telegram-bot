<script setup lang="ts">
import GameTable from "../components/GameTable.vue";
import GameType from "../types/GameType.ts";
import {onMounted, ref} from "vue";

const completedGames = ref<string[]>([]);

const games = ref<{
  name: string,
  path: string,
  games: GameType[],
}[]>()

onMounted(async () => {

  // Get the games data
  const gameData = await fetch("../data/games.json")
      .then(response => response.json())
      .then(data => data);

  // Get the games
  for (let gameDatum of gameData) {
    gameDatum.games = await fetch(gameDatum.path)
        .then(response => response.json())
        .then(data => data);
  }

  //
  games.value = gameData;

  // Get the stored games
  const storedGames = localStorage.getItem("completedGames");

  // If there are no games stored, create an empty array
  completedGames.value = storedGames ? JSON.parse(storedGames) : [];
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

      <template v-for="(game, index) in games" :key="game.name">
        <input type="radio"
               name="game_tab"
               role="tab"
               class="tab"
               :aria-label="game.name"
               :checked="index === 0"
        />
        <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">
          <GameTable
              :games="game.games"
              :completedGames="completedGames"
              :completeGame="completeGame"
          />
        </div>
      </template>

      <!-- Main Tab -->
      <!--      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Main" checked/>-->
      <!--      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">-->
      <!--        <GameTable-->
      <!--            :games="mainGames"-->
      <!--            :completedGames="completedGames"-->
      <!--            :completeGame="completeGame"-->
      <!--        />-->
      <!--      </div>-->

      <!--      &lt;!&ndash; Age Tab &ndash;&gt;-->
      <!--      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Age"/>-->
      <!--      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">-->
      <!--        <GameTable-->
      <!--            :games="agedGames"-->
      <!--            :completedGames="completedGames"-->
      <!--            :completeGame="completeGame"-->
      <!--        />-->
      <!--      </div>-->

      <!--      &lt;!&ndash; Claim Tab &ndash;&gt;-->
      <!--      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Claim"/>-->
      <!--      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">-->
      <!--        <GameTable-->
      <!--            :games="claimGames"-->
      <!--            :completedGames="completedGames"-->
      <!--            :completeGame="completeGame"-->
      <!--        />-->
      <!--      </div>-->

      <!--      &lt;!&ndash; Tap Tab &ndash;&gt;-->
      <!--      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Tap"/>-->
      <!--      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">-->
      <!--        <GameTable-->
      <!--            :games="tapGames"-->
      <!--            :completedGames="completedGames"-->
      <!--            :completeGame="completeGame"-->
      <!--        />-->
      <!--      </div>-->

      <!--      &lt;!&ndash; Others &ndash;&gt;-->
      <!--      <input type="radio" name="my_tabs_2" role="tab" class="tab" aria-label="Others"/>-->
      <!--      <div role="tabpanel" class="tab-content bg-base-100 border-base-300 rounded-box p-6">-->
      <!--        Tab content 3-->
      <!--      </div>-->

    </div>

  </div>
</template>

<style scoped>

</style>