<script lang="ts" setup>
import IconHamburger from '@/components/icons/IconHamburger.vue'

type MenuType = {
  id: string
  name: string
  url: string
  children?: MenuType[]
}

const menus: MenuType[] = [
  {
    id: 'home',
    name: 'Home',
    url: '/'
  },
  {
    id: 'about',
    name: 'About',
    url: '/about'
  },
  {
    id: 'config',
    name: 'Config',
    url: '/',
    children: [
      {
        id: 'list',
        name: 'List',
        url: '/configs'
      },
      {
        id: 'create',
        name: 'Create',
        url: '/create-config'
      }
    ]
  },
  {
    id: 'account',
    name: 'Account',
    url: '/',
    children: [
      {
        id: 'list',
        name: 'List',
        url: '/configs'
      },
      {
        id: 'create',
        name: 'Create',
        url: '/create-config'
      }
    ]
  }
]
</script>

<template>
  <div class="drawer drawer-end flex-none">
    <!-- Hamburger Button -->
    <input id="uSidebar" class="drawer-toggle" type="checkbox" />
    <div class="drawer-content">
      <label class="drawer-button btn btn-square btn-ghost" for="uSidebar">
        <IconHamburger />
      </label>
    </div>

    <!-- Drawer Content -->
    <div class="drawer-side z-10">
      <label aria-label="close sidebar" class="drawer-overlay" for="uSidebar"></label>
      <ul class="menu p-4 w-96 min-h-full bg-base-200 text-base-content z-10">
        <li v-for="menu in menus" :key="menu.id">
          <!-- Single Menu -->
          <template v-if="!menu.children || menu.children.length === 0">
            <a :href="menu.url" class="font-bold">
              {{ menu.name }}
            </a>
          </template>

          <!-- Menu With Children -->
          <template v-else>
            <details open>
              <!-- Menu Title -->
              <summary>
                <h2 class="font-bold">
                  {{ menu.name }}
                </h2>
              </summary>

              <!-- Menu Children -->
              <ul>
                <li v-for="item in menu.children" :key="item.id">
                  <a :href="item.url">{{ item.name }}</a>
                </li>
              </ul>
            </details>
          </template>
        </li>
      </ul>
    </div>
  </div>
</template>

<style scoped></style>
