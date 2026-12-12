#if canImport(Testing)
import Testing
import Untrusted

@Suite("Untrusted Swift Export Tests")
struct UntrustedExportTests {
    @Test("Untrusted swift module imported cleanly")
    func testSwiftModuleLoads() throws {
        #expect(Bool(true), "Untrusted swift module imported cleanly")
    }
}
#elseif canImport(XCTest)
import XCTest
import Untrusted

final class UntrustedExportTests: XCTestCase {
    func testSwiftModuleLoads() throws {
        XCTAssertTrue(true, "Untrusted swift module imported cleanly")
    }
}
#endif
