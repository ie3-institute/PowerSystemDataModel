/*
 * © 2026. TU Dortmund University,
 * Institute of Energy Systems, Energy Efficiency and Energy Economics,
 * Research group Distribution grid planning and operation
 */
package edu.ie3.datamodel.io.source.sql

import edu.ie3.datamodel.io.connectors.SqlConnector
import edu.ie3.datamodel.io.factory.timeseries.SqlIdCoordinateFactory
import edu.ie3.test.helper.TestContainerHelper
import edu.ie3.util.geo.GeoUtils
import org.testcontainers.containers.Container
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.spock.Testcontainers
import org.testcontainers.utility.DockerImageName
import org.testcontainers.utility.MountableFile
import spock.lang.Shared
import spock.lang.Specification
import tech.units.indriya.quantity.Quantities
import tech.units.indriya.unit.Units

/**
 * The coordinates of this source are stored as {@code geometry(Point, 4326)} instead of
 * {@code geography(POINT)}, so that the queries are covered for both column types.
 */
@Testcontainers
class SqlIdCoordinateSourceGeometryIT extends Specification implements TestContainerHelper {

  @Shared
  PostgreSQLContainer postgisSQLContainer = new PostgreSQLContainer(DockerImageName.parse("postgis/postgis:14-3.3").asCompatibleSubstituteFor("postgres"))

  @Shared
  SqlIdCoordinateSource source

  @Shared
  def knownCoordinate = GeoUtils.buildPoint(51.5, 7.438)

  def setupSpec() {
    MountableFile sqlImportFile = getMountableFile("_coordinates/coordinates_geometry.sql")
    postgisSQLContainer.copyFileToContainer(sqlImportFile, "/home/coordinates.sql")
    Container.ExecResult res = postgisSQLContainer.execInContainer("psql", "-Utest", "-f/home/coordinates.sql")
    assert res.stderr.empty : res.stderr

    def connector = new SqlConnector(postgisSQLContainer.jdbcUrl, postgisSQLContainer.username, postgisSQLContainer.password)
    source = new SqlIdCoordinateSource(connector, "public", "coordinates", new SqlIdCoordinateFactory())
  }

  def "A SqlIdCoordinateSource reads a coordinate of a geometry column"() {
    expect:
    source.getCoordinate(67775).get().coordinate == knownCoordinate.coordinate
    source.getCoordinates(67775, 531137).size() == 2
    source.allCoordinates.size() == 4
  }

  def "A SqlIdCoordinateSource finds the id of a coordinate of a geometry column"() {
    expect: "the query has to carry the SRID, otherwise nothing matches"
    source.getId(knownCoordinate) == Optional.of(67775)
  }

  def "A SqlIdCoordinateSource finds the nearest coordinates of a geometry column"() {
    when: "the distance operator compares the column against the queried point"
    def nearest = source.getNearestCoordinates(knownCoordinate, 2)

    then:
    nearest.size() == 2
    nearest.first().coordinateB.coordinate == knownCoordinate.coordinate
  }

  def "A SqlIdCoordinateSource finds the corner points of a geometry column"() {
    when:
    def cornerPoints = source.findCornerPoints(GeoUtils.buildPoint(51.47, 7.4), Quantities.getQuantity(50000, Units.METRE))

    then:
    !cornerPoints.empty
  }
}
