<script setup lang="ts">
import GameType from "../types/GameType.ts";
import {computed} from "vue";

const {
  index,
  game,
  completedGames,
} = defineProps<{
  index: number,
  game: GameType,
  completedGames: string[],
}>();

const isCompleted = computed(() => completedGames.includes(game.name));

function onCheckboxChange(event: Event) {
  const checkbox = event.target as HTMLInputElement;

  if (checkbox.checked) {
    completeGame(game);
  } else {
    removeGame(game);
  }
}

function completeGame(game: GameType) {
  // Add the game to the array
  completedGames.push(game.name);

  // Save the array to local storage
  localStorage.setItem("completedGames", JSON.stringify(completedGames));
}

function removeGame(game: GameType) {
  // Remove the game from the array
  completedGames.splice(completedGames.indexOf(game.name), 1);

  // Save the array to local storage
  localStorage.setItem("completedGames", JSON.stringify(completedGames));
}

</script>

<template>
  <tr :class="{ 'line-through': isCompleted }" class="hover cursor-pointer">
    <td class="flex justify-center">
      <input
          type="checkbox"
          :checked="isCompleted"
          class="checkbox checkbox-sm"
          @change="onCheckboxChange"
      />
    </td>
    <th>{{ index + 1 }}</th>
    <th>{{ game.name }}</th>
    <td>
      <a
          :href="game.url"
          target="_blank"
          class="link break-words"
          :class="isCompleted? 'link-neutral' : 'link-primary'"
      >
        {{ game.url }}
      </a>
    </td>
  </tr>
</template>

<style scoped>

</style>