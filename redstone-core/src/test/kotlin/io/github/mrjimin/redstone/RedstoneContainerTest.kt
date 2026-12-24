package io.github.mrjimin.redstone

import io.github.mrjimin.redstone.annotations.Component
import kotlin.test.*

class RedstoneContainerTest {

    @Component
    class Repo
    class Service(val repo: Repo)
    class A(val b: B)
    class B(val a: A)

    @Test
    fun `등록한 객체를 그대로 돌려준다`() {
        val container = RedstoneContainer()
        val repo = Repo()
        container.registerInstance(repo)

        assertSame(repo, container.get(Repo::class))
    }

    @Test
    fun `생성자를 자동 주입한다`() {
        val container = RedstoneContainer()
        val service = container.get(Service::class)

        assertSame(container.get(Repo::class), service.repo)
    }

    @Test
    fun `순환 참조는 에러가 난다`() {
        assertFailsWith<IllegalStateException> { RedstoneContainer().get(A::class) }
    }

    @Test
    fun `Component를 찾는다`() {
        val found = ComponentScanner.scan(RedstoneContainerTest::class.java)

        assertContains(found, Repo::class)
    }
}